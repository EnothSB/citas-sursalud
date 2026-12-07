/*
 * Cliente web: consume la API REST de la clínica Sur Salud con fetch.
 * Interfaz con componentes Basecoat (estilo shadcn/ui) compilados con Tailwind CSS.
 * Estudiante: Enoth Salcedo Blandon · Docente: Elizabeth Paola Narváez Paz
 */
const $ = (sel) => document.querySelector(sel);
const fechaLocal = (dias) => new Date(Date.now() + dias * 86400000 - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10);

async function api(metodo, url, cuerpo) {
  const opciones = { method: metodo, headers: { "Content-Type": "application/json" } };
  if (cuerpo) opciones.body = JSON.stringify(cuerpo);
  const respuesta = await fetch(url, opciones);
  const datos = await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    const detalle = datos && datos.detalles && datos.detalles.length ? " (" + datos.detalles.join("; ") + ")" : "";
    throw new Error((datos && datos.mensaje ? datos.mensaje : "Error " + respuesta.status) + detalle);
  }
  return datos;
}

function avisar(texto, tipo) {
  const aviso = $("#aviso");
  $("#aviso-texto").textContent = texto;
  if (tipo === "error") aviso.setAttribute("data-variant", "destructive"); else aviso.removeAttribute("data-variant");
  aviso.hidden = false;
  clearTimeout(avisar.t);
  avisar.t = setTimeout(() => { aviso.hidden = true; }, 7000);
}

const texto = (s) => String(s).replace(/[&<>"]/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]));
const celdas = (valores) => valores.map((v) => "<td>" + v + "</td>").join("");
const ESTILO_ESTADO = {
  PROGRAMADA: '<span class="badge">Programada</span>',
  ATENDIDA: '<span class="badge border-transparent bg-emerald-600 text-white">Atendida</span>',
  CANCELADA: '<span class="badge" data-variant="destructive">Cancelada</span>',
};
const estado = (e) => ESTILO_ESTADO[e] || texto(e);
const vacio = (columnas, mensaje) => '<tr><td colspan="' + columnas + '" class="py-8 text-center text-muted-foreground">' + mensaje + "</td></tr>";
const fechaBonita = (f) => new Date(f + "T00:00").toLocaleDateString("es-CO", { weekday: "short", day: "numeric", month: "short", year: "numeric" });

/* Tema claro / oscuro */
$("#tema").addEventListener("click", () => {
  const oscuro = document.documentElement.classList.toggle("dark");
  localStorage.setItem("tema", oscuro ? "oscuro" : "claro");
});

/* Pestañas */
const CARGAR = { citas: () => cargarCitas(), pacientes: () => cargarPacientes(), medicos: () => cargarMedicos(), reportes: () => cargarReporte() };
document.querySelectorAll('[role="tab"]').forEach((tab) => tab.addEventListener("click", () => {
  document.querySelectorAll('[role="tab"]').forEach((t) => t.setAttribute("aria-selected", String(t === tab)));
  document.querySelectorAll(".vista").forEach((v) => { v.hidden = v.id !== "vista-" + tab.dataset.vista; });
  CARGAR[tab.dataset.vista]().catch((e) => avisar(e.message, "error"));
}));

/* Confirmación con diálogo (en lugar de confirm del navegador) */
function confirmar(mensaje) {
  const dialogo = $("#confirmar");
  $("#confirmar-texto").textContent = mensaje;
  dialogo.showModal();
  return new Promise((resolver) => {
    dialogo.onclick = (e) => {
      const accion = e.target.closest("[data-accion]");
      if (e.target === dialogo || accion) { dialogo.close(); resolver(accion ? accion.dataset.accion === "si" : false); }
    };
    dialogo.oncancel = () => resolver(false);
  });
}

let pacientes = [], medicos = [];

async function cargarListas() {
  [pacientes, medicos] = await Promise.all([api("GET", "pacientes"), api("GET", "medicos")]);
  const conservar = (sel, html) => { const v = $(sel).value; $(sel).innerHTML = html; if (v && $(sel).querySelector('option[value="' + v + '"]')) $(sel).value = v; };
  conservar("#c-paciente", pacientes.map((p) => '<option value="' + p.id + '">' + texto(p.nombre) + " · " + p.documento + "</option>").join(""));
  const opcionesMedicos = medicos.map((m) => '<option value="' + m.id + '">' + texto(m.nombre) + " · " + texto(m.especialidad) + "</option>").join("");
  conservar("#c-medico", opcionesMedicos);
  conservar("#agenda-medico", opcionesMedicos);
}

async function cargarHorasLibres() {
  const medico = $("#c-medico").value, fecha = $("#c-fecha").value;
  const select = $("#c-hora");
  if (!medico || !fecha) { select.innerHTML = ""; return; }
  const d = await api("GET", "medicos/" + medico + "/disponibilidad?fecha=" + fecha);
  select.innerHTML = d.horasLibres.length ? d.horasLibres.map((h) => "<option>" + h + "</option>").join("") : '<option value="">Sin franjas libres</option>';
}

async function cargarCitas() {
  await cargarListas();
  await cargarHorasLibres();
  const parametros = new URLSearchParams();
  if ($("#filtro-fecha").value) parametros.set("fecha", $("#filtro-fecha").value);
  if ($("#filtro-estado").value) parametros.set("estado", $("#filtro-estado").value);
  const citas = await api("GET", "citas?" + parametros);
  $("#tabla-citas").innerHTML = citas.map((c) => "<tr>" + celdas([
      '<span class="text-muted-foreground">' + c.id + "</span>", fechaBonita(c.fecha), '<span class="font-medium tabular-nums">' + c.hora + "</span>",
      texto(c.paciente), texto(c.medico), '<span class="text-muted-foreground">' + texto(c.especialidad) + "</span>", estado(c.estado)]) +
    '<td class="text-right">' + (c.estado === "PROGRAMADA" ? '<button class="btn text-destructive" data-variant="ghost" data-size="sm" data-cancelar="' + c.id + '">Cancelar</button>' : "") + "</td></tr>").join("") ||
    vacio(8, "No hay citas con esos filtros.");
}

$("#tabla-citas").addEventListener("click", async (e) => {
  const boton = e.target.closest("[data-cancelar]");
  if (!boton) return;
  const id = boton.dataset.cancelar;
  if (!(await confirmar("La cita #" + id + " quedará como cancelada en el historial y la franja se liberará."))) return;
  try { await api("DELETE", "citas/" + id); avisar("Cita #" + id + " cancelada. La franja quedó libre.", "ok"); await cargarCitas(); }
  catch (err) { avisar(err.message, "error"); }
});

$("#form-cita").addEventListener("submit", async (e) => {
  e.preventDefault();
  const datos = Object.fromEntries(new FormData(e.target));
  try {
    const cita = await api("POST", "citas", { pacienteId: +datos.pacienteId, medicoId: +datos.medicoId, fecha: datos.fecha, hora: datos.hora });
    avisar("Cita #" + cita.id + " agendada el " + fechaBonita(cita.fecha) + " a las " + cita.hora + " con " + cita.medico + " (consultorio " + cita.consultorio + ").", "ok");
    await cargarCitas();
  } catch (err) { avisar(err.message, "error"); }
});
["#c-medico", "#c-fecha"].forEach((s) => $(s).addEventListener("change", () => cargarHorasLibres().catch((e) => avisar(e.message, "error"))));
["#filtro-fecha", "#filtro-estado"].forEach((s) => $(s).addEventListener("change", () => cargarCitas().catch((e) => avisar(e.message, "error"))));

async function cargarPacientes() {
  await cargarListas();
  $("#tabla-pacientes").innerHTML = pacientes.map((p) => "<tr>" + celdas([
      '<span class="font-medium">' + texto(p.nombre) + "</span>", '<span class="tabular-nums">' + p.documento + "</span>", p.telefono, '<span class="text-muted-foreground">' + texto(p.correo) + "</span>"]) +
    '<td class="text-right"><button class="btn" data-variant="outline" data-size="sm" data-historial="' + p.id + '">Ver citas</button></td></tr>').join("") ||
    vacio(5, "Todavía no hay pacientes.");
}

$("#tabla-pacientes").addEventListener("click", async (e) => {
  const boton = e.target.closest("[data-historial]");
  if (!boton) return;
  const p = pacientes.find((x) => x.id == boton.dataset.historial);
  try {
    const citas = await api("GET", "pacientes/" + p.id + "/citas");
    $("#titulo-historial").textContent = "Historial de " + p.nombre;
    $("#sub-historial").textContent = citas.length + (citas.length === 1 ? " cita registrada" : " citas registradas");
    $("#historial").innerHTML = citas.map((c) =>
      '<div class="flex items-center justify-between gap-3 rounded-lg border p-3"><div class="min-w-0"><p class="truncate text-sm font-medium">' + fechaBonita(c.fecha) + " · " + c.hora +
      '</p><p class="truncate text-sm text-muted-foreground">' + texto(c.medico) + " · " + texto(c.especialidad) + " · " + texto(c.consultorio) + "</p></div>" + estado(c.estado) + "</div>").join("") ||
      '<p class="text-sm text-muted-foreground">Este paciente no tiene citas.</p>';
  } catch (err) { avisar(err.message, "error"); }
});

$("#form-paciente").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const p = await api("POST", "pacientes", Object.fromEntries(new FormData(e.target)));
    avisar("Paciente " + p.nombre + " registrado con el id " + p.id + ".", "ok");
    e.target.reset();
    await cargarPacientes();
  } catch (err) { avisar(err.message, "error"); }
});

async function cargarMedicos() {
  await cargarListas();
  $("#tabla-medicos").innerHTML = medicos.map((m) => "<tr>" + celdas([
      '<span class="font-medium">' + texto(m.nombre) + "</span>", '<span class="badge" data-variant="secondary">' + texto(m.especialidad) + "</span>",
      texto(m.consultorio), '<span class="tabular-nums">' + m.horaInicio + " – " + m.horaFin + "</span>"]) +
    '<td class="text-right"><button class="btn" data-variant="outline" data-size="sm" data-agenda="' + m.id + '">Ver agenda</button></td></tr>').join("");
  await cargarAgenda();
}

async function cargarAgenda() {
  const id = $("#agenda-medico").value, fecha = $("#agenda-fecha").value;
  if (!id || !fecha) return;
  const m = medicos.find((x) => x.id == id);
  const [agenda, libres] = await Promise.all([api("GET", "medicos/" + id + "/agenda?fecha=" + fecha), api("GET", "medicos/" + id + "/disponibilidad?fecha=" + fecha)]);
  $("#titulo-agenda").textContent = "Agenda de " + m.nombre + " · " + m.horaInicio + " – " + m.horaFin;
  $("#tabla-agenda").innerHTML = agenda.map((c) => "<tr>" + celdas(['<span class="font-medium tabular-nums">' + c.hora + "</span>", texto(c.paciente), c.documentoPaciente, estado(c.estado)]) +
    '<td class="text-right">' + (c.estado === "PROGRAMADA" ? '<button class="btn" data-variant="outline" data-size="sm" data-atender="' + c.id + '">Marcar atendida</button>' : "") + "</td></tr>").join("") ||
    vacio(5, "No tiene citas este día.");
  $("#libres").innerHTML = libres.horasLibres.map((h) => '<span class="badge tabular-nums" data-variant="outline">' + h + "</span>").join("") ||
    '<span class="text-sm text-muted-foreground">No quedan franjas libres.</span>';
  $("#h-ini").value = m.horaInicio;
  $("#h-fin").value = m.horaFin;
}

$("#tabla-medicos").addEventListener("click", (e) => {
  const boton = e.target.closest("[data-agenda]");
  if (!boton) return;
  $("#agenda-medico").value = boton.dataset.agenda;
  cargarAgenda().then(() => $("#titulo-agenda").scrollIntoView({ behavior: "smooth", block: "center" })).catch((err) => avisar(err.message, "error"));
});
$("#tabla-agenda").addEventListener("click", async (e) => {
  const boton = e.target.closest("[data-atender]");
  if (!boton) return;
  try { await api("PATCH", "citas/" + boton.dataset.atender + "/atender"); avisar("Cita #" + boton.dataset.atender + " marcada como atendida.", "ok"); await cargarAgenda(); }
  catch (err) { avisar(err.message, "error"); }
});
["#agenda-medico", "#agenda-fecha"].forEach((s) => $(s).addEventListener("change", () => cargarAgenda().catch((e) => avisar(e.message, "error"))));
$("#form-horario").addEventListener("submit", async (e) => {
  e.preventDefault();
  const datos = Object.fromEntries(new FormData(e.target));
  try {
    const m = await api("PUT", "medicos/" + $("#agenda-medico").value + "/horario", { horaInicio: datos.horaInicio.slice(0, 5), horaFin: datos.horaFin.slice(0, 5) });
    avisar("Nuevo horario de " + m.nombre + ": " + m.horaInicio + " – " + m.horaFin + ".", "ok");
    await cargarMedicos();
  } catch (err) { avisar(err.message, "error"); }
});

async function cargarReporte() {
  const r = await api("GET", "reportes/resumen");
  const e = r.citasPorEstado;
  const indicador = (titulo, valor, detalle) => '<div class="card" data-size="sm"><header><p>' + titulo + '</p><h2 class="text-3xl font-semibold tabular-nums">' + valor +
    '</h2></header><section><p class="text-xs text-muted-foreground">' + detalle + "</p></section></div>";
  $("#indicadores").innerHTML = [
    indicador("Pacientes", r.pacientes, "Registrados en el sistema"),
    indicador("Médicos", r.medicos, "Con agenda activa"),
    indicador("Citas", r.citas, r.citasDeHoy + " para hoy"),
    indicador("Programadas", e.PROGRAMADA, e.ATENDIDA + " atendidas · " + e.CANCELADA + " canceladas"),
  ].join("");
  const maximo = Math.max(1, ...r.citasPorMedico.map((f) => f.total));
  $("#tabla-reporte").innerHTML = r.citasPorMedico.map((f) => "<tr>" + celdas([
      '<span class="font-medium">' + texto(f.medico) + "</span>", '<span class="text-muted-foreground">' + texto(f.especialidad) + "</span>",
      '<div class="flex h-2 w-full overflow-hidden rounded-full bg-muted" title="Programadas, atendidas y canceladas">' +
        '<div class="bg-primary" style="width:' + (100 * f.programadas / maximo) + '%"></div>' +
        '<div class="bg-emerald-600" style="width:' + (100 * f.atendidas / maximo) + '%"></div>' +
        '<div class="bg-destructive" style="width:' + (100 * f.canceladas / maximo) + '%"></div></div>']) +
    ['<td class="text-right font-medium tabular-nums">' + f.total, f.programadas, f.atendidas, f.canceladas].map((v, i) => i ? '<td class="text-right tabular-nums">' + v : v).join("</td>") + "</td></tr>").join("");
}

$("#c-fecha").value = fechaLocal(1);
$("#c-fecha").min = fechaLocal(0);
$("#agenda-fecha").value = fechaLocal(1);
cargarCitas().catch((e) => avisar(e.message, "error"));

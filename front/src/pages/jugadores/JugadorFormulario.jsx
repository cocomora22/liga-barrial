import { useEffect, useMemo, useState } from "react";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import { listarEquipos } from "../../services/equipoService";
import { actualizarJugador, crearJugador, listarJugadores, obtenerJugador } from "../../services/jugadorService";

/** Siguiente código libre: busca el JUG-NNNN más alto y le suma 1 (JUG-0039 -> JUG-0040). */
function siguienteCodigo(jugadores) {
  const max = jugadores
    .map((j) => /^JUG-(\d{4})$/.exec(j.codigo))
    .filter(Boolean)
    .reduce((m, r) => Math.max(m, Number(r[1])), 0);
  return `JUG-${String(max + 1).padStart(4, "0")}`;
}
import { erroresDeCampo, mensajeError } from "../../utils/errores";
import { validarJugador } from "../../utils/validarJugador";

const VACIO = { codigo: "", nombre: "", cedula: "", fechaNacimiento: "", numeroCamiseta: "", estado: "HABILITADO", equipoId: "" };

/**
 * Un solo formulario para crear y editar:
 *   /jugadores/nuevo       -> POST /api/v1/jugadores
 *   /jugadores/:id/editar  -> PUT  /api/v1/jugadores/{id}
 * Formulario REACTIVO: cada cambio vuelve a calcular los errores (validarJugador),
 * se muestra el mensaje bajo cada campo tocado y "Guardar" queda deshabilitado mientras haya errores.
 * Los 400 (errores por campo) y 409 (regla de negocio) del back también se muestran.
 */
export default function JugadorFormulario() {
  const { id } = useParams();
  const esEdicion = Boolean(id);
  const navigate = useNavigate();

  // Desde el detalle de un equipo se llega con ?equipo=ID: el select ya viene elegido
  const [params] = useSearchParams();
  const [form, setForm] = useState({ ...VACIO, equipoId: params.get("equipo") ?? "" });
  const [tocados, setTocados] = useState({});
  const [equipos, setEquipos] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [guardando, setGuardando] = useState(false);
  const [errorBack, setErrorBack] = useState("");
  const [erroresBack, setErroresBack] = useState({});

  // Carga el select de equipos (RF6) y, si es edición, el jugador
  useEffect(() => {
    const tareas = [listarEquipos().then(setEquipos)];
    if (!esEdicion) {
      // Al crear, el código viene propuesto en orden (se puede cambiar; el back igual valida que no se repita)
      tareas.push(listarJugadores().then((js) => setForm((f) => (f.codigo ? f : { ...f, codigo: siguienteCodigo(js) }))));
    }
    if (esEdicion) {
      tareas.push(
        obtenerJugador(id).then((j) =>
          setForm({
            codigo: j.codigo,
            nombre: j.nombre,
            cedula: j.cedula,
            fechaNacimiento: j.fechaNacimiento,
            numeroCamiseta: String(j.numeroCamiseta),
            estado: j.estado,
            equipoId: String(j.equipoId),
          })
        )
      );
    }
    Promise.all(tareas)
      .catch((e) => setErrorBack(mensajeError(e)))
      .finally(() => setCargando(false));
  }, [id, esEdicion]);

  const errores = useMemo(() => validarJugador(form), [form]);
  const hayErrores = Object.keys(errores).length > 0;

  const cambiar = (campo) => (e) => {
    setForm({ ...form, [campo]: e.target.value });
    setTocados({ ...tocados, [campo]: true });
    setErroresBack({ ...erroresBack, [campo]: undefined }); // el error del back se limpia al corregir
  };
  const tocar = (campo) => () => setTocados({ ...tocados, [campo]: true });

  // Error a mostrar en un campo: primero el del front (si fue tocado), luego el que devolvió el back
  const errorDe = (campo) => (tocados[campo] && errores[campo]) || erroresBack[campo];

  const guardar = async (e) => {
    e.preventDefault();
    if (hayErrores) return;
    setGuardando(true);
    setErrorBack("");
    setErroresBack({});
    const datos = {
      codigo: form.codigo.trim().toUpperCase(),
      nombre: form.nombre.trim(),
      cedula: form.cedula.trim(),
      fechaNacimiento: form.fechaNacimiento,
      numeroCamiseta: Number(form.numeroCamiseta),
      estado: form.estado,
      equipoId: Number(form.equipoId),
    };
    try {
      if (esEdicion) {
        await actualizarJugador(id, datos);
        navigate("/jugadores", { state: { mensaje: `Jugador ${datos.codigo} actualizado (200 OK).` } });
      } else {
        const creado = await crearJugador(datos);
        navigate("/jugadores", { state: { mensaje: `Jugador ${creado.codigo} inscrito en ${creado.equipoNombre} (201 Created).` } });
      }
    } catch (err) {
      setErrorBack(mensajeError(err)); // 400, 404 o 409 con el mensaje del back
      setErroresBack(erroresDeCampo(err));
    } finally {
      setGuardando(false);
    }
  };

  const Campo = ({ nombre, label, children }) => (
    <label className="campo">
      <span>{label} <b className="req">*</b></span>
      {children}
      {errorDe(nombre) && <small className="error-campo">{errorDe(nombre)}</small>}
    </label>
  );
  const clase = (campo) => (errorDe(campo) ? "invalido" : "");

  return (
    <section>
      <header className="cabecera">
        <div>
          <span className="etiqueta">{esEdicion ? `PUT /api/v1/jugadores/${id}` : "POST /api/v1/jugadores"}</span>
          <h1>{esEdicion ? "Editar jugador" : "Inscribir jugador"}</h1>
        </div>
      </header>

      <form className="card formulario" onSubmit={guardar} noValidate>
        {cargando ? (
          <p className="muted form-seccion">Cargando…</p>
        ) : (
          <>
          <div className="form-seccion">
          <h3>Datos del jugador</h3>
          <div className="campos">
            {Campo({ nombre: "codigo", label: "Código", children: (
              <input value={form.codigo} onChange={cambiar("codigo")} onBlur={tocar("codigo")} placeholder="JUG-0040" className={clase("codigo")} />
            ) })}
            {Campo({ nombre: "nombre", label: "Nombre completo", children: (
              <input value={form.nombre} onChange={cambiar("nombre")} onBlur={tocar("nombre")} placeholder="Pedro Toapanta" className={clase("nombre")} />
            ) })}
            {Campo({ nombre: "cedula", label: "Cédula", children: (
              <input value={form.cedula} onChange={cambiar("cedula")} onBlur={tocar("cedula")} placeholder="1712345683" maxLength={10} inputMode="numeric" className={clase("cedula")} />
            ) })}
            {Campo({ nombre: "fechaNacimiento", label: "Fecha de nacimiento", children: (
              <input type="date" value={form.fechaNacimiento} onChange={cambiar("fechaNacimiento")} onBlur={tocar("fechaNacimiento")} className={clase("fechaNacimiento")} />
            ) })}
          </div>
          </div>
          <div className="form-seccion">
          <h3>Inscripción en el equipo</h3>
          <div className="campos">
            {Campo({ nombre: "numeroCamiseta", label: "Número de camiseta", children: (
              <input type="number" min={1} max={99} step={1} value={form.numeroCamiseta} onChange={cambiar("numeroCamiseta")} onBlur={tocar("numeroCamiseta")} placeholder="10" className={clase("numeroCamiseta")} />
            ) })}
            {Campo({ nombre: "estado", label: "Estado", children: (
              <select value={form.estado} onChange={cambiar("estado")} onBlur={tocar("estado")} className={clase("estado")}>
                <option value="HABILITADO">HABILITADO</option>
                <option value="SANCIONADO">SANCIONADO</option>
              </select>
            ) })}
            {Campo({ nombre: "equipoId", label: "Equipo", children: (
              <select value={form.equipoId} onChange={cambiar("equipoId")} onBlur={tocar("equipoId")} className={clase("equipoId")}>
                <option value="">— Seleccione un equipo —</option>
                {equipos.map((eq) => (
                  <option key={eq.id} value={eq.id}>
                    {eq.nombre} ({eq.inscritos}/{eq.maxJugadores}){eq.inscritos >= eq.maxJugadores ? " · LLENO" : ""}
                  </option>
                ))}
              </select>
            ) })}
          </div>
          </div>
          </>
        )}

        {errorBack && <div className="alerta">{errorBack}</div>}

        <div className="acciones-form">
          <Link className="btn" to="/jugadores">Cancelar</Link>
          <button className="btn primario" disabled={hayErrores || guardando || cargando} title={hayErrores ? "Corrija los campos marcados" : ""}>
            {guardando ? "Guardando…" : "Guardar"}
          </button>
        </div>
      </form>
    </section>
  );
}

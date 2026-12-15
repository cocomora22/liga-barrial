import { useMemo, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { crearEquipo } from "../../services/equipoService";
import { erroresDeCampo, mensajeError } from "../../utils/errores";

/** Mismas reglas que EquipoRequest en el back (@NotBlank, @Size 3..80, @Min 5, @Max 25). */
function validarEquipo(f) {
  const e = {};
  const nombre = f.nombre.trim();
  if (!nombre) e.nombre = "El nombre del equipo es obligatorio";
  else if (nombre.length < 3 || nombre.length > 80) e.nombre = "El nombre debe tener entre 3 y 80 caracteres";

  if (f.maxJugadores === "") e.maxJugadores = "El máximo de jugadores es obligatorio";
  else if (!Number.isInteger(Number(f.maxJugadores))) e.maxJugadores = "Debe ser un número entero";
  else if (Number(f.maxJugadores) < 5) e.maxJugadores = "Un equipo debe permitir mínimo 5 jugadores";
  else if (Number(f.maxJugadores) > 25) e.maxJugadores = "Un equipo puede tener máximo 25 jugadores";
  return e;
}

/** /equipos/nuevo -> POST /api/v1/equipos. Muestra el 400 por campo y el 409 (nombre repetido) del back. */
export default function EquipoFormulario() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ nombre: "", maxJugadores: "11" });
  const [tocados, setTocados] = useState({});
  const [guardando, setGuardando] = useState(false);
  const [errorBack, setErrorBack] = useState("");
  const [erroresBack, setErroresBack] = useState({});

  const errores = useMemo(() => validarEquipo(form), [form]);
  const hayErrores = Object.keys(errores).length > 0;
  const errorDe = (c) => (tocados[c] && errores[c]) || erroresBack[c];

  const cambiar = (campo) => (e) => {
    setForm({ ...form, [campo]: e.target.value });
    setTocados({ ...tocados, [campo]: true });
    setErroresBack({ ...erroresBack, [campo]: undefined });
  };

  const guardar = async (e) => {
    e.preventDefault();
    if (hayErrores) return;
    setGuardando(true);
    setErrorBack("");
    setErroresBack({});
    try {
      const creado = await crearEquipo({ nombre: form.nombre.trim(), maxJugadores: Number(form.maxJugadores) });
      navigate(`/equipos/${creado.id}`);
    } catch (err) {
      setErrorBack(mensajeError(err));
      setErroresBack(erroresDeCampo(err));
    } finally {
      setGuardando(false);
    }
  };

  const iniciales = form.nombre.trim().split(/\s+/).filter(Boolean).map((p) => p[0]).join("").slice(0, 2).toUpperCase() || "?";

  return (
    <section>
      <Link className="volver" to="/equipos">← Todos los equipos</Link>
      <header className="cabecera">
        <div>
          <span className="etiqueta">POST /api/v1/equipos</span>
          <h1>Nuevo equipo</h1>
        </div>
      </header>

      <form className="card formulario" onSubmit={guardar} noValidate>
        <div className="form-seccion equipo-form">
          <div className="equipo-escudo grande">{iniciales}</div>
          <div className="campos">
            <label className="campo">
              <span>Nombre del equipo <b className="req">*</b></span>
              <input value={form.nombre} onChange={cambiar("nombre")} onBlur={() => setTocados({ ...tocados, nombre: true })}
                     placeholder="Deportivo La Ferroviaria" className={errorDe("nombre") ? "invalido" : ""} autoFocus />
              {errorDe("nombre") && <small className="error-campo">{errorDe("nombre")}</small>}
            </label>
            <label className="campo">
              <span>Máximo de jugadores (5 a 25) <b className="req">*</b></span>
              <input type="number" min={5} max={25} step={1} value={form.maxJugadores} onChange={cambiar("maxJugadores")}
                     onBlur={() => setTocados({ ...tocados, maxJugadores: true })} className={errorDe("maxJugadores") ? "invalido" : ""} />
              {errorDe("maxJugadores") && <small className="error-campo">{errorDe("maxJugadores")}</small>}
            </label>
          </div>
        </div>

        {errorBack && <div className="alerta">{errorBack}</div>}

        <div className="acciones-form">
          <Link className="btn" to="/equipos">Cancelar</Link>
          <button className="btn primario" disabled={hayErrores || guardando}>{guardando ? "Guardando…" : "Crear equipo"}</button>
        </div>
      </form>
    </section>
  );
}

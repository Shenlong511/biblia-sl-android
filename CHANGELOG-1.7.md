# Biblia SL 1.7 — qué cambió

## El "trabado" al deslizar (título/barra superior)
En la 1.6 el título (imagen grande) y la barra de botones estaban dentro de
un `AnimatedVisibility` que se mostraba/ocultaba según si la lista estaba
"arriba del todo", y además se escondía la barra de estado del sistema. Al
esconderse la barra, el espacio disponible cambiaba de golpe; en listas
cortas (o en horizontal) el contenido ya cabía sin deslizar, la lista
volvía a "estar arriba", la barra reaparecía, y así en bucle: parpadeo y
trabones. En la 1.7:
- La barra superior se encoge/crece **junto con el deslizamiento** (sin
  saltos) y ya no se esconde la barra de estado del sistema.
- El banner grande vive como primer elemento de **Inicio** y se desliza
  como cualquier otro contenido.
- La app rota sin recrearse (no pierde el versículo abierto ni parpadea).

## Errores corregidos
- **Se cerraba al buscar** en ciertos casos: la caché de libros se usaba
  desde dos hilos a la vez (búsqueda y lector). Ahora es segura entre hilos.
- Los archivos JSON de `assets` se leían sin cerrarse (fuga de recursos).
- **"Continuar leyendo"** solo se actualizaba al entrar desde la lista de
  capítulos; ahora se guarda al abrir cualquier capítulo.
- **Anterior / Siguiente** apilaba un capítulo por pulsación y Atrás
  repasaba todos. Ahora reemplaza el capítulo actual.
- El panel del versículo tenía fondo negro fijo: con el tema claro el texto
  (que sigue el color del tema) podía quedar ilegible. Ahora usa los colores
  del tema.
- Con el teclado abierto en pantalla de borde a borde el contenido quedaba
  tapado: ahora sube con el teclado.
- Las notas se leían y escribían en dos pasos (podía perderse una); ahora
  en una sola transacción.
- Los favoritos solo se podían quitar desde el lector; ahora también
  desde **Guardados**.
- El README decía que la traducción se cambiaba en Ajustes, pero no había
  selector ahí. Ahora sí.
- La versión que se muestra se lee del propio paquete (ya no queda
  desfasada).
- Abrir un libro grande (Salmos…) ya no congela la pantalla: se lee en
  segundo plano.

## Interfaz modernizada (Material 3)
- Paleta nueva (azul cielo + dorado), tema **Automático / Claro / Oscuro**
  (si ya elegiste claro u oscuro en la 1.6, se respeta).
- De borde a borde, barra inferior de navegación (Inicio · Buscar ·
  Guardados · Ajustes); en horizontal/tableta pasa a riel lateral.
- Lector tipo libro (tipografía serif, versículos numerados sin tarjetas),
  menú ⋮ con traducción y tamaño de letra, botones Anterior/Siguiente
  arriba y al final del capítulo.
- Panel de versículo con Favorito, Nota, Copiar y Compartir.
- Capítulos en cuadrícula adaptable; libros con progreso ("3 de 50 leídos").
- Ajustes ordenados en secciones; colores personalizados con muestra
  "Original" y botón "Restablecer todos los colores".

## Búsqueda
- Ignora acentos y mayúsculas ("Jesus" encuentra "Jesús").
- Varias palabras: deben aparecer todas. Resultados resaltados.
- Abreviaturas de citas: "Jn 3,16", "1 Co 13", "Sal 23", "Hch 2:1-4", "Ap 21".
- Al tocar un resultado, abre el capítulo **en ese versículo**.
- Si cambias de traducción, se repite la búsqueda.

## Sobre la Reina-Valera 1960
No se incluye: tiene derechos de autor (Sociedades Bíblicas Unidas) y no
es de dominio público. Se mantiene la **Reina-Valera 1909**, que sí lo es.

# Efficient Sort — Kotlin

Implementación de la especificación [08_Efficient_Sort.md](../../../../docs/core/algorithms/08_Efficient_Sort.md) en **Kotlin**, con un enfoque manual y minimalista.

**ES:** Se implementan `quickSort`, `mergeSort`, `heapSort` y `redBlackTreeSort` sobre `IntArray?`, con comparaciones propias, un max-heap plano y un árbol LLRB con contador. El proyecto usa Gradle con el plugin de Kotlin JVM y Kotest sobre la plataforma JUnit 5 para las pruebas.

**EN:** `quickSort`, `mergeSort`, `heapSort` and `redBlackTreeSort` are implemented over `IntArray?`, with hand-written comparisons, a flat max-heap and a counted LLRB tree. The project uses Gradle with the Kotlin JVM plugin and Kotest on the JUnit 5 platform for tests.

---

## 📂 Archivos y estructura / Files & Structure

| Archivo / Directory | Propósito / Purpose |
|---|---|
| `lib/src/main/kotlin/efficient_sort/EfficientSort.kt` | Código fuente: `object EfficientSort`, los cuatro algoritmos, el nodo `RedBlackNode` y los helpers `internal` de la superficie de prueba / Source: `object EfficientSort`, the four algorithms, `RedBlackNode` and the `internal` test-surface helpers |
| `lib/src/test/kotlin/efficient_sort/EfficientSortTest.kt` | Suite Kotest `StringSpec` con los casos de la especificación y las invariantes de heap y árbol / Kotest `StringSpec` suite with the specification cases and heap/tree invariants |
| `lib/build.gradle.kts` | Configuración del subproyecto: Kotlin JVM, toolchain Java 21 y dependencias de prueba / Subproject configuration: Kotlin JVM, Java 21 toolchain and test dependencies |
| `settings.gradle.kts` | Nombre del proyecto y subproyecto `lib` / Project name and `lib` subproject |
| `gradle/libs.versions.toml` | Catálogo de versiones de Kotlin, Kotest y las bibliotecas opcionales / Version catalog for Kotlin, Kotest and the optional libraries |
| `gradle/wrapper/` | Wrapper de Gradle 9.6.1 / Gradle 9.6.1 wrapper |
| `gradlew`, `gradlew.bat` | Scripts del wrapper / Wrapper scripts |
| `.gitignore` | Ignora `build/`, `.gradle/`, `.kotlin/` y `bin/` / Ignores `build/`, `.gradle/`, `.kotlin/` and `bin/` |
| `.gitattributes` | Normaliza finales de línea de los scripts / Normalises script line endings |

**ES:** La ubicación esperada por la especificación es `src/` y `test/`; este proyecto usa el layout estándar de Gradle (`lib/src/main/kotlin/` y `lib/src/test/kotlin/`) porque el andamiaje procede de la tarea `init` de Gradle. La separación `main`/`test` es la convención del *build tool* y no altera el contrato; el runner es la tarea `test` de Gradle, no un `run_tests` propio.

**EN:** The specification's expected location is `src/` and `test/`; this project uses Gradle's standard layout (`lib/src/main/kotlin/` and `lib/src/test/kotlin/`) because the scaffolding comes from Gradle's `init` task. The `main`/`test` split is the build tool's convention and does not alter the contract; the runner is Gradle's `test` task, not a separate `run_tests`.

## 🛠️ Enfoque y construcción / Approach & Build

**ES:** El andamiaje procede de la tarea `init` de Gradle (las cabeceras generadas de `settings.gradle.kts` y `lib/build.gradle.kts` lo indican); no se repitió la inicialización en este sprint. El código de los cuatro algoritmos, el nodo propio y la suite se escribieron a mano sobre ese esqueleto. No se usan rutinas de ordenamiento ni árboles balanceados de biblioteca: solo se emplean arrays, listas y el *append* amortizado como almacenamiento.

**EN:** The scaffolding comes from Gradle's `init` task (the generated headers of `settings.gradle.kts` and `lib/build.gradle.kts` show it); initialisation was not repeated in this sprint. The four algorithms, the module's own node and the suite were written by hand on that skeleton. No library sorting or balanced-tree routines are used: only arrays, lists and amortised append as storage.

## 📄 Configuración clave / Key Configuration

**ES:** `lib/build.gradle.kts` aplica `org.jetbrains.kotlin.jvm` (2.3.21) y `java-library`, fija Java 21 como toolchain y declara `kotest-runner-junit5` y `kotest-assertions-core` (6.2.4) como dependencias de prueba, con `junit-platform-launcher` en tiempo de ejecución. El catálogo `gradle/libs.versions.toml` centraliza las versiones; `commons-math3` y `guava` figuran en el catálogo y en el bloque `dependencies` generado, pero este módulo no las usa. `org.gradle.configuration-cache=true` está activo.

**EN:** `lib/build.gradle.kts` applies `org.jetbrains.kotlin.jvm` (2.3.21) and `java-library`, pins Java 21 as the toolchain and declares `kotest-runner-junit5` and `kotest-assertions-core` (6.2.4) as test dependencies, with `junit-platform-launcher` at runtime. The `gradle/libs.versions.toml` catalog centralises versions; `commons-math3` and `guava` appear in the catalog and the generated `dependencies` block, but this module does not use them. `org.gradle.configuration-cache=true` is enabled.

## 🚀 Compilación y ejecución / Build & Run

```bash
./gradlew clean build
./gradlew test --rerun-tasks
```

**Salida real / Actual output:**

```text
Reusing configuration cache.
> Task :lib:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :lib:clean
> Task :lib:processTestResources NO-SOURCE
> Task :lib:processResources NO-SOURCE
> Task :lib:compileKotlin
> Task :lib:compileJava NO-SOURCE
> Task :lib:classes UP-TO-DATE
> Task :lib:jar
> Task :lib:assemble
> Task :lib:compileTestKotlin
> Task :lib:compileTestJava NO-SOURCE
> Task :lib:testClasses UP-TO-DATE
> Task :lib:test
> Task :lib:check
> Task :lib:build

BUILD SUCCESSFUL in 2s
5 actionable tasks: 5 executed
Configuration cache entry reused.
```

**Informe JUnit real / Actual JUnit report:**

```text
lib/build/test-results/test/TEST-efficient_sort.EfficientSortTest.xml: tests="11" skipped="0" failures="0" errors="0"
```

**ES:** 11 pruebas ejecutadas, 0 fallos, 0 errores y 0 omitidas. La compilación con `compileKotlin` y `compileTestKotlin` no emite warnings. La misma suite se ejecutó además con el runner del monorepo (`scripts/data/gradle_test.sh`) con resultado verde.

**EN:** 11 tests executed, 0 failures, 0 errors and 0 skipped. Compilation with `compileKotlin` and `compileTestKotlin` emits no warnings. The same suite also ran through the monorepo runner (`scripts/data/gradle_test.sh`) with a green result.

## 🧠 Algoritmos y operaciones / Algorithms & Operations

| Operación / Operation | Entrada → salida / Input → output | Complejidad / Complexity | Notas / Notes |
|---|---|---|---|
| `quickSort(arr: IntArray?)` | `IntArray? → IntArray?` | Tiempo `O(n log n)` promedio y `O(n²)` peor; pila `O(log n)` / average and worst time; stack | Hoare con pivote central; in-place, devuelve la misma instancia; `null` → `null` / Hoare with middle pivot; in-place, returns the same instance |
| `mergeSort(arr: IntArray?)` | `IntArray? → IntArray?` | Tiempo `O(n log n)` en todos los casos; memoria auxiliar `O(n)` en el pico / time in all cases; peak auxiliary memory | Top-down, estable al preferir la izquierda; devuelve una secuencia nueva y preserva la entrada, incluso vacía o de un elemento / Top-down, stable by preferring the left; returns a new sequence and preserves input, even empty or single |
| `heapSort(arr: IntArray?)` | `IntArray? → IntArray?` | Tiempo `O(n log n)` peor; auxiliar `O(1)` / worst time; auxiliary | Max-heap plano con `sift_down` iterativo y construcción bottom-up `O(n)`; in-place, devuelve la misma instancia / Flat max-heap with iterative `sift_down` and `O(n)` bottom-up build; in-place, returns the same instance |
| `redBlackTreeSort(arr: IntArray?)` | `IntArray? → IntArray?` | Construcción `O(n log(d + 1))` y emisión `Θ(n)`; `O(d)` nodos y `O(n)` salida / build and emission; nodes and output | LLRB 2-3 con contador por clave; devuelve una secuencia nueva y preserva la entrada / Counted LLRB 2-3; returns a new sequence and preserves input |

**ES:** Las cotas suponen comparaciones y operaciones de almacenamiento de coste constante, que `IntArray` ofrece con acceso y escritura indexados sin boxeo. La memoria auxiliar del heap es constante porque el descenso es iterativo; quick solo retiene una pila logarítmica al recurrir la partición menor; merge acumula `O(n log n)` de asignaciones totales, aunque su memoria viva máxima es `O(n)`; el árbol guarda un nodo por clave distinta y repite cada clave según su contador al emitir.

**EN:** Bounds assume constant-cost comparisons and storage operations, which `IntArray` provides with indexed access and writes without boxing. Heap auxiliary memory is constant because descent is iterative; quick retains only a logarithmic stack by recursing on the smaller partition; merge accumulates `O(n log n)` total allocation, although its peak live memory is `O(n)`; the tree stores one node per distinct key and repeats each key by its count on emission.

### Quick Sort: separar antes de ordenar / Separate before sorting

**ES:** La partición de Hoare no coloca el pivote en su posición final: devuelve una frontera `p` con `low <= p < high` que separa dos regiones. El índice izquierdo avanza mientras encuentra valores menores que el pivote y el derecho retrocede mientras encuentra mayores; cuando ambos se detienen, intercambia los valores mal situados y ambos avanzan, incluso si son iguales. Esa condición es la que evita que los duplicados bloqueen el proceso. La invariante es «todo lo que queda a la izquierda del índice izquierdo es `<= pivot`, todo lo que queda a la derecha del derecho es `>= pivot`, y el centro está pendiente». Al cruzarse los índices no queda centro. La terminación se apoya en que la frontera es estrictamente menor que `high` y en que cada llamada reduce el intervalo; el helper recursa sobre la partición menor e itera sobre la mayor, por lo que la pila es `O(log n)`. Cada partición cuesta `O(n)`; divisiones equilibradas dan `O(n log n)` de media, pero el pivote central determinista no garantiza el peor caso, que sigue siendo `O(n²)`.

**EN:** Hoare's partition does not place the pivot in its final position: it returns a boundary `p` with `low <= p < high` that separates two regions. The left index advances while it finds values smaller than the pivot and the right index retreats while it finds larger ones; when both stop, it swaps the misplaced values and both advance, even when equal. That condition is what prevents duplicates from stalling the process. The invariant is “everything left of the left index is `<= pivot`, everything right of the right index is `>= pivot`, and the middle is pending”. When the indices cross, no middle remains. Termination relies on the boundary being strictly below `high` and on each call shrinking the interval; the helper recurses on the smaller partition and iterates over the larger, so the stack is `O(log n)`. Each partition costs `O(n)`; balanced splits give `O(n log n)` on average, but the deterministic middle pivot does not guarantee the worst case, which remains `O(n²)`.

**ES:** Ejemplo razonado con `[2, 3, 1]`: el pivote es `arr[1] = 3`. El índice izquierdo se detiene en `0` porque `2 < 3`; el derecho se detiene en `2` porque `1` no es mayor que `3`. Se intercambian `3` y `1`, la secuencia queda `[2, 1, 3]` y los índices se cruzan, así que la frontera es `1`. El valor de la frontera (`1`) no es el pivote; solo indica que `[2, 1]` y `[3]` no se mezclan. Ordenar `[2, 1]` produce `[1, 2]` y la concatenación implícita de las dos regiones ya ordenadas da `[1, 2, 3]`, sin fusión posterior.

**EN:** Worked example with `[2, 3, 1]`: the pivot is `arr[1] = 3`. The left index stops at `0` because `2 < 3`; the right index stops at `2` because `1` is not greater than `3`. They swap `3` and `1`, the sequence becomes `[2, 1, 3]` and the indices cross, so the boundary is `1`. The boundary value (`1`) is not the pivot; it only states that `[2, 1]` and `[3]` do not mix. Sorting `[2, 1]` yields `[1, 2]`, and the implicit concatenation of the two sorted regions gives `[1, 2, 3]` with no later merge.

### Merge Sort: ordenar antes de unir / Sort before joining

**ES:** Merge no adivina un pivote: divide por tamaño hasta obtener secuencias de cero o un elemento, que ya están ordenadas, y resuelve el problema de unir dos secuencias ordenadas. La cabeza menor de las dos es el menor valor pendiente global, porque cada cabeza es el mínimo de su propia parte. La invariante de la fusión es «lo escrito está ordenado y contiene exactamente los elementos consumidos»; tomar la cabeza menor conserva ambas propiedades y agotar las dos partes prueba orden y multiplicidad. Preferir la cabeza izquierda cuando son iguales conserva el orden relativo de las apariciones iguales: eso es estabilidad. La división por mitades da `O(log n)` niveles, cada nivel consume `O(n)` y el caso base termina la recursión. La implementación top-down crea copias de las mitades y del resultado; la memoria viva máxima es `O(n)`, pero la asignación acumulada por nivel es `O(n log n)`.

**EN:** Merge does not guess a pivot: it divides by size until sequences of zero or one element, which are already sorted, and solves joining two sorted sequences. The smaller of the two heads is the global remaining minimum, because each head is the minimum of its own part. The merge invariant is “what is written is sorted and contains exactly the consumed items”; choosing the smaller head preserves both properties, and exhausting both parts proves order and multiplicity. Preferring the left head on equality preserves the relative order of equal occurrences: that is stability. Halving gives `O(log n)` levels, each level consumes `O(n)`, and the base case ends the recursion. The top-down implementation copies the halves and the result; peak live memory is `O(n)`, but cumulative allocation per level is `O(n log n)`.

**ES:** Ejemplo razonado con `[4, 1, 3, 2]`: se divide en `[4, 1]` y `[3, 2]`, que se ordenan como `[1, 4]` y `[2, 3]`. La fusión compara `1` con `2` y elige `1`; después `4` con `2` y elige `2`; después `4` con `3` y elige `3`; finalmente agrega el `4` restante. La secuencia nueva es `[1, 2, 3, 4]` y el arreglo de entrada no cambió. El caso de un elemento devuelve `copyOf()`, no la misma instancia, para que la propiedad «secuencia nueva» también se cumpla en el caso base.

**EN:** Worked example with `[4, 1, 3, 2]`: it splits into `[4, 1]` and `[3, 2]`, sorted as `[1, 4]` and `[2, 3]`. The merge compares `1` with `2` and chooses `1`; then `4` with `2` and chooses `2`; then `4` with `3` and chooses `3`; finally it appends the remaining `4`. The new sequence is `[1, 2, 3, 4]` and the input array is unchanged. The single-element case returns `copyOf()`, not the same instance, so the “new sequence” ownership rule also holds in the base case.

### Heap Sort: conservar solo el orden necesario / Retain only the needed order

**ES:** Un heap no ordena todos los valores entre sí: garantiza que cada padre sea `>=` sus hijos en un max-heap y, por transitividad, que la raíz sea un máximo. Los hermanos no tienen orden obligatorio. El árbol es completo y se guarda implícitamente en el arreglo: los hijos de `i` están en `2i + 1` y `2i + 2`. La construcción bottom-up empieza en los últimos padres (`n/2 - 1`) y desciende hasta la raíz; así los subárboles hijos ya son heaps cuando se necesitan. `sift_down` recibe subárboles hijos correctos: si el padre es menor que el mayor de sus hijos, los intercambia, repara ese nivel y deja un posible defecto solo más abajo; termina en una hoja o en un padre suficientemente grande. La construcción cuesta `O(n)` porque la suma de alturas está acotada, no `n log n`. Al ordenar, la invariante es «prefijo `[0, end)` es un heap, sufijo `(end, n)` está ordenado y todo valor del prefijo es `<=` todo valor del sufijo». Cada extracción intercambia la raíz con el último elemento activo, reduce el heap y desciende la nueva raíz: `O(log n)` por extracción y `O(n log n)` en total, con `O(1)` auxiliar.

**EN:** A heap does not order all values against one another: it ensures each parent is `>=` its children in a max-heap and, by transitivity, that the root is a maximum. Siblings need no particular order. The tree is complete and stored implicitly in the array: the children of `i` are at `2i + 1` and `2i + 2`. Bottom-up construction starts at the last parents (`n/2 - 1`) and descends to the root, so child subtrees are already heaps when needed. `sift_down` receives correct child subtrees: if the parent is smaller than its larger child, it swaps them, repairs that level and leaves any defect only below; it stops at a leaf or a sufficiently large parent. Construction costs `O(n)` because the height-weighted sum is bounded, not `n log n`. While sorting, the invariant is “prefix `[0, end)` is a heap, suffix `(end, n)` is sorted, and every prefix value is `<=` every suffix value”. Each extraction swaps the root with the last active item, shrinks the heap and sifts the new root down: `O(log n)` per extraction and `O(n log n)` overall, with `O(1)` auxiliary space.

**ES:** Ejemplo razonado con `[2, 1, 3]`: la construcción parte de la raíz `2`, cuyos hijos son `1` y `3`; el mayor es `3`, se intercambian y el heap queda `[3, 1, 2]`. La primera extracción intercambia `3` con el último activo y deja `[2, 1 | 3]`; el descenso del prefijo no cambia nada porque `2 >= 1`. La segunda extracción intercambia `2` con `1` y deja `[1 | 2, 3]`; el resultado es `[1, 2, 3]`. No se usa in-order: el heap `[3, 1, 2]` daría `1, 3, 2`, que no está ordenado.

**EN:** Worked example with `[2, 1, 3]`: construction starts at root `2`, whose children are `1` and `3`; the larger is `3`, they swap and the heap becomes `[3, 1, 2]`. The first extraction swaps `3` with the last active item and leaves `[2, 1 | 3]`; sifting the prefix changes nothing because `2 >= 1`. The second extraction swaps `2` with `1` and leaves `[1 | 2, 3]`; the result is `[1, 2, 3]`. In-order is not used: heap `[3, 1, 2]` would yield `1, 3, 2`, which is not sorted.

### Red-Black Tree Sort: ordenar enlaces sin formar una cadena / Order links without forming a chain

**ES:** Un árbol binario de búsqueda impone orden entre subárboles: todas las claves izquierdas son menores y todas las derechas mayores. Una entrada creciente puede convertirlo en una cadena y costar `O(n²)`. El árbol rojo-negro añade reglas que acotan la altura: la raíz es negra, ninguna hoja ausente (`NIL`) es roja, ningún nodo rojo tiene hijo rojo y todos los caminos de un nodo a una hoja ausente tienen la misma altura negra. LLRB 2-3 interpreta un enlace rojo izquierdo como la unión de dos nodos binarios en un nodo lógico de dos claves; los enlaces negros separan esos nodos lógicos. Insertar un nodo rojo conserva la altura negra, aunque puede crear temporalmente un enlace derecho rojo o dos rojos seguidos. La reparación aplica tres reglas en orden: girar a la izquierda si hay un enlace rojo a la derecha y no a la izquierda; girar a la derecha si hay dos rojos seguidos a la izquierda; cambiar colores si ambos hijos son rojos. Al terminar cada inserción se pinta negra la raíz. Con `d` claves distintas, la altura es `O(log(d + 1))`, cada inserción cuesta `O(log(d + 1))` y la construcción total `O(n log(d + 1))`. La emisión in-order recorre izquierda, repite la clave según su contador y recorre derecha: por inducción sobre los subárboles, la salida queda ordenada y conserva todas las apariciones, en `Θ(n)`, no `O(log n)`.

**EN:** A binary search tree orders subtrees: every left key is smaller and every right key larger. Increasing input can turn it into a chain costing `O(n²)`. The red-black tree adds rules that bound height: the root is black, no absent leaf (`NIL`) is red, no red node has a red child, and every path from a node to an absent leaf has the same black height. LLRB 2-3 treats a red left link as joining two binary nodes into a logical two-key node; black links separate those logical nodes. Inserting a red node preserves black height, though it may temporarily create a red right link or consecutive reds. Repair applies three rules in order: rotate left if there is a red right link and no red left link; rotate right if there are two consecutive left reds; flip colours if both children are red. Each completed insertion blackens the root. With `d` distinct keys, height is `O(log(d + 1))`, each insertion costs `O(log(d + 1))` and total construction is `O(n log(d + 1))`. In-order emission visits left, repeats the key by its count and visits right: by induction over subtrees, output is sorted and preserves every occurrence, in `Θ(n)`, not `O(log n)`.

**ES:** Ejemplo razonado: insertar `1` produce una raíz negra `1`. Insertar `2` crea un enlace derecho rojo; la rotación izquierda convierte `2` en la raíz negra y deja `1` como hijo izquierdo rojo. Insertar `3` crea un enlace derecho rojo bajo `2`; como el hijo izquierdo también es rojo, el cambio de colores deja `2` rojo con hijos `1` y `3` negros, y el ennegrecimiento final de la raíz devuelve `2` negro. Reinsertar `2` no crea otro nodo: incrementa su contador. Un recorrido in-order de ese árbol emite `1`, `2` (dos veces si se insertó dos veces) y `3`, que es la secuencia ordenada con la multiplicidad correcta.

**EN:** Worked example: inserting `1` produces a black root `1`. Inserting `2` creates a red right link; a left rotation makes `2` the black root and leaves `1` as a red left child. Inserting `3` creates a red right link under `2`; since the left child is also red, colour flipping leaves `2` red with black children `1` and `3`, and the final root blackening returns black `2`. Reinserting `2` does not create another node: it increments its count. An in-order traversal of that tree emits `1`, `2` (twice if inserted twice) and `3`, the sorted sequence with the correct multiplicity.

## 🧩 Decisiones de diseño / Design decisions

| Decisión / Decision | Alternativa considerada / Alternative | Razón / Reason |
|---|---|---|
| `IntArray` como secuencia plana mutable / `IntArray` as the flat mutable sequence | `List<Int>` o `Array<Int>` | Acceso y escritura indexados en `O(1)` sin boxeo, que es lo que las cotas de referencia suponen y lo que permite el heap plano y el in-place / `O(1)` indexed access and writes without boxing, which the reference bounds assume and which enables the flat heap and in-place work |
| `object EfficientSort` como espacio de nombres / `object EfficientSort` as namespace | Funciones de nivel superior o una clase con instancia / Top-level functions or an instantiable class | Agrupa las cuatro operaciones del contrato y deja los helpers privados o `internal` sin estado compartido / Groups the four contract operations and keeps helpers private or `internal` with no shared state |
| `null` sobre `IntArray?` como `absent` / `null` over `IntArray?` as `absent` | `Option`/`Maybe` o un centinela numérico / `Option`/`Maybe` or a numeric sentinel | Kotlin tiene tipos anulables nativos; `null` distingue ausencia de `[]`, `[0]` y `[-1]` sin envoltorio adicional / Kotlin has native nullable types; `null` distinguishes absence from `[]`, `[0]` and `[-1]` without an extra wrapper |
| Quick: Hoare con pivote central y recursión sobre la partición menor / Quick: Hoare with middle pivot and recursion on the smaller partition | Lomuto o pivote aleatorio / Lomuto or random pivot | Hoare avanza con los duplicados y la recursión sobre la parte menor acota la pila a `O(log n)`; Lomuto deja `O(n²)` con todos iguales / Hoare advances with duplicates and smaller-part recursion bounds the stack to `O(log n)`; Lomuto is `O(n²)` on all-equal input |
| Merge: top-down con copias de mitades / Merge: top-down with half copies | Bottom-up con buffer auxiliar / Bottom-up with a scratch buffer | Reproduce la referencia y mantiene la fusión manual y la estabilidad; el coste es asignación acumulada `O(n log n)` con pico `O(n)` / Reproduces the reference and keeps manual merging and stability; the cost is `O(n log n)` cumulative allocation with `O(n)` peak |
| Heap: max-heap plano con `sift_down` iterativo / Heap: flat max-heap with iterative `sift_down` | `sift_down` recursivo / Recursive `sift_down` | El descenso iterativo mantiene `O(1)` auxiliar y la construcción bottom-up `O(n)` / Iterative descent keeps `O(1)` auxiliary space and the `O(n)` bottom-up build |
| Árbol: LLRB 2-3 con contador / Tree: counted LLRB 2-3 | Okasaki o rojo-negro convencional / Okasaki or conventional red-black | Es la referencia de la especificación; el contador conserva duplicados y la emisión in-order es lineal / It is the specification's reference; the count preserves duplicates and in-order emission is linear |
| Una sola suite `StringSpec` con casos compartidos y pruebas de invariantes separadas / One `StringSpec` suite with shared cases and separate invariant tests | Una suite por algoritmo / One suite per algorithm | Los diez casos del mismo contrato se comparten entre los cuatro sujetos; heap y árbol tienen invariantes propias y se agrupan aparte / The ten cases of the same contract are shared by the four subjects; heap and tree have their own invariants and are grouped separately |
| Helpers `internal` como superficie de prueba (Vía A) / `internal` helpers as test surface (Path A) | Helpers públicos (Vía B) / Public helpers (Path B) | La suite vive en el mismo módulo y puede acceder a `internal`; la API pública de dominio sigue siendo solo las cuatro funciones / The suite lives in the same module and can access `internal`; the public domain API remains only the four functions |

## 🔀 Adaptaciones idiomáticas / Idiomatic adaptations

| Especificación / Specification | Adaptación / Adaptation | Justificación / Justification |
|---|---|---|
| `quick_sort`, `merge_sort`, `heap_sort`, `red_black_tree_sort` | `quickSort`, `mergeSort`, `heapSort`, `redBlackTreeSort` | camelCase es la convención de nombres de Kotlin; el contrato observable no cambia / camelCase is Kotlin's naming convention; the observable contract is unchanged |
| `absent` como ausencia conceptual / `absent` as conceptual absence | `null` en el tipo `IntArray?` | Kotlin distingue `null` de una secuencia vacía presente; no hace falta `Option` por restricción / Kotlin distinguishes `null` from a present empty sequence; `Option` is not required by restriction |
| Ubicación esperada `src/` y `test/run_tests.ext` / Expected location `src/` and `test/run_tests.ext` | `lib/src/main/kotlin/` y `lib/src/test/kotlin/`, runner `./gradlew test` | Layout y runner de Gradle, generados por su tarea `init`; la separación fuente/pruebas se conserva / Gradle layout and runner generated by its `init` task; the source/test split is preserved |
| `NIL` como hoja conceptual negra / `NIL` as conceptual black leaf | `null` en `left`/`right`; `isRed(null)` es falso y no se leen campos / `null` in `left`/`right`; `isRed(null)` is false and no fields are read | Los tipos anulables de Kotlin representan la hoja ausente sin crear un nodo centinela / Kotlin nullable types represent the absent leaf without a sentinel node |
| `div(high - low, 2)` para el índice del pivote / `div(high - low, 2)` for the pivot index | `(high - low) shr 1` | División entera hacia abajo para tamaños no negativos; el desplazamiento evita desbordar al sumar / Floor integer division for non-negative sizes; shifting avoids overflow while adding |
| `Node.init(value)` | Constructor `RedBlackNode(value)` | Kotlin usa constructores como forma idiomática de inicialización / Kotlin uses constructors as the idiomatic initialisation form |
| `append node.key to result` repetido `count` veces / append repeated `count` times | `MutableList.add` en un `repeat(count)` y `toIntArray()` al final / `MutableList.add` inside `repeat(count)` and `toIntArray()` at the end | El *append* amortizado es `O(1)` y la conversión final `O(n)`, así la emisión sigue siendo `Θ(n)` / Amortised append is `O(1)` and the final conversion is `O(n)`, so emission remains `Θ(n)` |

## 🚨 Indicadores de fallo / Failure indicators

| Operación / Operation | Situación de fallo / Failure situation | Indicador / Indicator | Ejemplo / Example |
|---|---|---|---|
| `quickSort` | Entrada ausente / Absent input | `null` | `EfficientSort.quickSort(null)` → `null` |
| `mergeSort` | Entrada ausente / Absent input | `null` | `EfficientSort.mergeSort(null)` → `null` |
| `heapSort` | Entrada ausente / Absent input | `null` | `EfficientSort.heapSort(null)` → `null` |
| `redBlackTreeSort` | Entrada ausente / Absent input | `null` | `EfficientSort.redBlackTreeSort(null)` → `null` |
| `heapBuild` (superficie de prueba / test surface) | Entrada ausente / Absent input | `null` | `EfficientSort.heapBuild(null)` → `null` |
| `siftDown` (superficie de prueba / test surface) | Límites inválidos: `n <= 0`, `n > size`, `root < 0` o `root >= n` / Invalid bounds | `null`, sin mutar la secuencia / `null`, without mutating the sequence | `EfficientSort.siftDown(arr, 0, 0)` → `null` |
| Caso ausente general / General absent case | Entrada `null`, distinta de `[]`, `[0]` y `[-1]` / `null` input, distinct from `[]`, `[0]` and `[-1]` | `null` | `quickSort(null)` → `null`; `quickSort(intArrayOf())` → `intArrayOf()` |

**ES:** No hay códigos numéricos ni booleanos de éxito: las cuatro operaciones devuelven la secuencia ordenada o `null`. Una entrada vacía devuelve una secuencia vacía presente, no `null`. No se lanzan excepciones para validar entradas; los `requireNotNull` de las rotaciones y del cambio de colores son precondiciones internas de funciones privadas, garantizadas por la inserción, y no son alcanzables desde la API pública.

**EN:** There are no numeric or boolean success codes: the four operations return the sorted sequence or `null`. Empty input returns a present empty sequence, not `null`. No exceptions are thrown to validate input; the `requireNotNull` calls in rotations and colour flipping are internal preconditions of private functions, guaranteed by insertion, and are unreachable from the public API.

## ✅ Cobertura de pruebas / Test coverage

| Caso de la especificación / Specification case | Cubierto / Covered | Prueba / Test | Notas / Notes |
|---|---|:--:|---|
| Secuencia desordenada / Unordered sequence | Sí / Yes | `EfficientSortTest.kt:147` | `quickSort`, `heapSort`, `mergeSort` y `redBlackTreeSort` comparten el ejecutor `sorts every case with ownership rules`; verifica orden, longitud, frecuencias y propiedad / all four share the `sorts every case with ownership rules` executor; checks order, length, frequencies and ownership |
| Secuencia con duplicados / Sequence with duplicates | Sí / Yes | `EfficientSortTest.kt:147` | Mismo ejecutor; las frecuencias confirman que no se pierden repeticiones / same executor; frequencies confirm no occurrence is lost |
| Todos iguales / All equal | Sí / Yes | `EfficientSortTest.kt:147` | Cubre la igualdad en Hoare y la multiplicidad del contador / covers equality in Hoare and counter multiplicity |
| Ascendente / Ascending | Sí / Yes | `EfficientSortTest.kt:147` | Entrada ya ordenada; quick y heap no degradan el resultado / already sorted input; quick and heap do not degrade the result |
| Secuencia ordenada inversamente / Reverse-ordered sequence | Sí / Yes | `EfficientSortTest.kt:147` | Entrada descendente / descending input |
| Secuencia de tamaño impar y par / Odd and even sized sequences | Sí / Yes | `EfficientSortTest.kt:147` | `[3, 1, 2]` y `[4, 2, 1, 3]`; el caso par e impar también aparece en la prueba de heap / odd and even sizes also appear in the heap test |
| Secuencia con negativos / Sequence with negatives | Sí / Yes | `EfficientSortTest.kt:147` | `[0, -5, 7, -2, 3]`; el orden usual de enteros cubre negativos y cero / ordinary integer order covers negatives and zero |
| Dos elementos / Two elements | Sí / Yes | `EfficientSortTest.kt:147` | `[2, 1]`, `[1, 2]` y `[1, 1]` / three two-element inputs |
| Negativos repetidos / Repeated negatives | Sí / Yes | `EfficientSortTest.kt:147` | `[-1, 0, -1]`; distingue `-1` válido de ausencia / distinguishes valid `-1` from absence |
| Un solo elemento y vacía / Single element and empty | Sí / Yes | `EfficientSortTest.kt:147` | `[1]` y `[]`; quick/heap conservan identidad y merge/árbol devuelven otra instancia / quick/heap retain identity and merge/tree return another instance |
| Entrada ausente / Absent input | Sí / Yes | `EfficientSortTest.kt:149` | `returns null for absent input, distinct from [], [0] and [-1]`, ejecutada para los cuatro sujetos / run for all four subjects |

**ES:** La suite tiene 11 pruebas y un solo archivo `StringSpec`. Ocho pruebas son el producto de cuatro sujetos por dos grupos (casos y ausencia); las otras tres son las invariantes: `heap keeps heap property after build and each extraction` (`EfficientSortTest.kt:162`) comprueba padre `>=` hijos, sufijo ordenado y prefijo `<=` sufijo tras construir y tras cada extracción, con tamaños pares e impares; `red-black tree keeps invariants after each insertion` (`EfficientSortTest.kt:186`) recorre `[1, 2]`, `[3, 2, 1]`, `[3, 1, 2]`, `[1..7]`, `[7..1]` y `[2, 2, 1, 3, 2]` verificando orden ABB con límites de ancestros, raíz negra, ausencia de rojo-rojo, igual altura negra, contadores positivos y ausencia de enlace derecho rojo tras cada inserción; `red-black tree counts duplicates in a single node` (`EfficientSortTest.kt:197`) comprueba que `2` repetido tres veces conserva un solo nodo con `count = 3`. Los casos de la tabla se ejecutan sobre copias aisladas de cada fixture.

**EN:** The suite has 11 tests in a single `StringSpec` file. Eight tests are the product of four subjects by two groups (cases and absence); the other three are invariants: `heap keeps heap property after build and each extraction` (`EfficientSortTest.kt:162`) checks parent `>=` children, sorted suffix and prefix `<=` suffix after building and after each extraction, with even and odd sizes; `red-black tree keeps invariants after each insertion` (`EfficientSortTest.kt:186`) walks `[1, 2]`, `[3, 2, 1]`, `[3, 1, 2]`, `[1..7]`, `[7..1]` and `[2, 2, 1, 3, 2]`, checking BST order with ancestor bounds, black root, no red-red links, equal black height, positive counts and no right-leaning red link after each insertion; `red-black tree counts duplicates in a single node` (`EfficientSortTest.kt:197`) checks that `2` repeated three times keeps a single node with `count = 3`. Table cases run on isolated copies of each fixture.

## ⚠️ Limitaciones conocidas / Known limitations

| Limitación / Limitation | Impacto / Impact | Alternativa o plan / Workaround or plan |
|---|---|---|
| `IntArray` se indexa con `Int` / `IntArray` is indexed by `Int` | Secuencias de más de `Int.MAX_VALUE` elementos no son representables / sequences longer than `Int.MAX_VALUE` elements are not representable | Es un límite físico del entorno, fuera del contrato y de los casos; requeriría almacenamiento segmentado / a physical environment limit outside the contract and cases; it would need segmented storage |

**ES:** No hay otras limitaciones conocidas: las cuatro operaciones cumplen el contrato, conservan la multiplicidad y respetan las cotas declaradas para los casos de la especificación.

**EN:** There are no other known limitations: the four operations meet the contract, preserve multiplicity and respect the declared bounds for the specification's cases.

## 📝 Notas de implementación / Implementation Notes

- **ES:** Kotlin no garantiza TCO general, pero este módulo no lo necesita: `quickSortHelper` recursa solo la partición menor e itera la mayor (pila `O(log n)`), `mergeSortCopy` divide a la mitad (profundidad `O(log n)`) y `insertNode` baja por la altura del LLRB (`O(log(d + 1))`). No se usa `tailrec`; la profundidad es logarítmica, no lineal.
  **EN:** Kotlin does not guarantee general TCO, but this module does not need it: `quickSortHelper` recurses only on the smaller partition and iterates the larger (stack `O(log n)`), `mergeSortCopy` halves (depth `O(log n)`) and `insertNode` descends by LLRB height (`O(log(d + 1))`). `tailrec` is not used; depth is logarithmic, not linear.
- **ES:** La ausencia es `null` sobre `IntArray?`; en el árbol, `null` en `left`/`right` representa `NIL` y `isRed(null)` devuelve `false` sin leer campos. El nodo `RedBlackNode` es propio y guarda `key`, `count`, `color`, `left` y `right`, sin puntero al padre.
  **EN:** Absence is `null` over `IntArray?`; in the tree, `null` in `left`/`right` represents `NIL` and `isRed(null)` returns `false` without reading fields. `RedBlackNode` is the module's own node and stores `key`, `count`, `color`, `left` and `right`, with no parent pointer.
- **ES:** Propiedad: `quickSort` y `heapSort` mutan y devuelven la misma instancia, incluso para cero o un elemento; `mergeSort` devuelve una copia nueva (`copyOf()` en el caso base) y `redBlackTreeSort` construye una lista y un `IntArray` nuevos. La entrada de merge y árbol nunca se modifica.
  **EN:** Ownership: `quickSort` and `heapSort` mutate and return the same instance, even for zero or one element; `mergeSort` returns a new copy (`copyOf()` in the base case) and `redBlackTreeSort` builds a new list and `IntArray`. Merge and tree never modify their input.
- **ES:** Memoria: el heap es `O(1)` auxiliar por el descenso iterativo; quick retiene `O(log n)` de pila; merge tiene pico `O(n)` pero asignación acumulada `O(n log n)` por las copias de cada nivel; el árbol usa `O(d)` nodos, una `MutableList` de `O(n)` y el `IntArray` de salida.
  **EN:** Memory: the heap is `O(1)` auxiliary thanks to iterative descent; quick retains `O(log n)` stack; merge peaks at `O(n)` but allocates `O(n log n)` cumulatively because of per-level copies; the tree uses `O(d)` nodes, an `O(n)` `MutableList` and the output `IntArray`.
- **ES:** Superficie de prueba (Vía A): `heapBuild`, `siftDown`, `llrbInsert`, `appendInOrder`, `Color` y `RedBlackNode` son `internal` para que la suite verifique invariantes sin abrir una API de dominio adicional. `siftDown` valida `0 <= root < n <= arr.size` antes de mutar y devuelve `null` sin cambios si la llamada es inválida; `llrbInsert` puede devolver una raíz roja y la prueba la ennegrece, igual que hace `redBlackTreeSort` en cada inserción.
  **EN:** Test surface (Path A): `heapBuild`, `siftDown`, `llrbInsert`, `appendInOrder`, `Color` and `RedBlackNode` are `internal` so the suite can verify invariants without opening an extra domain API. `siftDown` validates `0 <= root < n <= arr.size` before mutating and returns `null` unchanged for invalid calls; `llrbInsert` may return a red root and the test blackens it, as `redBlackTreeSort` does on every insertion.
- **ES:** Estabilidad: merge es estable porque prefiere la cabeza izquierda en igualdad; quick y heap no garantizan estabilidad. El orden de salida del árbol repite cada clave según su contador.
  **EN:** Stability: merge is stable because it prefers the left head on ties; quick and heap do not guarantee stability. Tree output repeats each key according to its count.
- **ES:** La implementación no usa `sorted`, `sort`, `min` ni `max` de biblioteca; solo la suite los usa para construir valores esperados (`values.sorted()`, `groupingBy`, `max()` en las comprobaciones de invariantes).
  **EN:** The implementation uses no library `sorted`, `sort`, `min` or `max`; only the suite uses them to build expected values (`values.sorted()`, `groupingBy`, `max()` in invariant checks).
- **ES:** Organización de pruebas: un único `StringSpec` con un ejecutor de casos compartido por los cuatro sujetos y tres pruebas de invariantes; cada caso copia su fixture y el runner de Gradle descubre todas las pruebas y propaga cualquier fallo al proceso.
  **EN:** Test organisation: a single `StringSpec` with a case executor shared by the four subjects and three invariant tests; every case copies its fixture, and Gradle's runner discovers every test and propagates any failure to the process.

**ES:** Este proyecto también está implementado en otros lenguajes. Explora el repositorio principal para consultar las demás versiones.

**EN:** This project is also implemented in other languages. Explore the main repository to see the other versions.

## 🔍 Checklist de validación / Validation checklist

- [x] **ES:** La suite nativa se ejecutó y su salida real está copiada en este README. / **EN:** The native suite ran and its real output is copied in this README.
- [x] **ES:** _Algoritmos y operaciones_ incluye explicación teórica (idea, invariantes, terminación, coste) y ejemplo razonado cuando el módulo pertenece a Core. / **EN:** _Algorithms & Operations_ includes theoretical explanation (idea, invariants, termination, cost) and a worked example for Core modules.
- [x] **ES:** Cada caso de la especificación tiene su fila en _Cobertura de pruebas_ (o `Omitido` con razón). / **EN:** Every specification case has its row in _Test coverage_ (or `Omitted` with a reason).
- [x] **ES:** Cada desviación del pseudocódigo, representación (incluyendo `Option`/`Maybe` por restricción para `absent`) o ubicación esperada está en _Adaptaciones idiomáticas_. / **EN:** Every deviation from pseudocode, representation (including `Option`/`Maybe` by restriction for `absent`), or expected location is in _Idiomatic adaptations_.
- [x] **ES:** Cada operación con fallo posible y coste real/mutabilidad está en _Indicadores de fallo_ y _Algoritmos y operaciones_. / **EN:** Every fallible operation and actual cost/mutability is in _Failure indicators_ and _Algorithms & Operations_.
- [x] **ES:** No hay rutas absolutas del autor, credenciales ni salidas inventadas. / **EN:** No author absolute paths, credentials, or invented outputs.
- [x] **ES:** Los enlaces relativos resuelven dentro del repositorio y el documento es bilingüe. / **EN:** Relative links resolve inside the repository and the document is bilingual.
- [x] **ES:** Ninguna sección repite en bloque lo que ya dice la especificación. / **EN:** No section copies the specification verbatim.

## 📚 Referencias / References

| Tipo / Kind | Referencia / Reference |
|---|---|
| Especificación / Specification | [`08_Efficient_Sort.md`](../../../../docs/core/algorithms/08_Efficient_Sort.md) |
| Guía por familias / Family guide | [`08_Efficient_Sort.md`](../../../../docs/implementations/08_Efficient_Sort.md) |
| Primera base del lenguaje / First language reference | `data_structures_basics` — [`README.md`](../data_structures_basics/README.md) |
| Segunda base del lenguaje / Second language reference | `numbers` — [`README.md`](../../foundations/numbers/README.md) |
| Acta de evidencia / Evidence record | [`kotlin.md`](../../../../docs/evidence/algorithms/efficient_sort/kotlin.md) |
| Guía de inicialización / Initialisation guide | [`00_Project_Initialization_Guide.md`](../../../../docs/core/00_Project_Initialization_Guide.md) |
| Adaptaciones idiomáticas / Idiomatic adaptations | [`AGENT_Template.md`](../../../../docs/AGENT_Template.md) |
| Validación de la documentación / Documentation validation | [`WORKFLOW.md`](../../../../docs/WORKFLOW.md) |
| Documentación oficial del lenguaje / Language official docs | [Kotlin official documentation](https://kotlinlang.org/docs/home.html) |

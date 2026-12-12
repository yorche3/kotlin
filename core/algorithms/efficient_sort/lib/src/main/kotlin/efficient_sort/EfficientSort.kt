package efficient_sort

/**
 * Ordenamientos por comparación del módulo 08 (spec `08_Efficient_Sort.md`).
 *
 * Contrato: una entrada ausente (`null`) devuelve ausencia; una entrada vacía devuelve una
 * secuencia vacía presente. Sin excepciones para validar las entradas.
 *
 * Propiedad de la salida:
 * - [quickSort] y [heapSort] ordenan in-place y devuelven la misma secuencia recibida, incluso
 *   para cero o un elemento.
 * - [mergeSort] y [redBlackTreeSort] devuelven una secuencia nueva sin modificar la entrada,
 *   incluso para cero o un elemento.
 *
 * Costes: quick es Hoare con pivote central, `O(n log n)` en promedio y `O(n^2)` en el peor caso,
 * con pila `O(log n)` porque solo recurre la partición menor; merge es `O(n log n)` en todos los
 * casos, estable y con buffer auxiliar `O(n)`; heap es `O(n log n)` con `O(1)` auxiliar sobre el
 * `IntArray` mutable y construcción bottom-up `O(n)`; el árbol rojo-negro LLRB 2-3 construye en
 * `O(n log(d + 1))` y emite en `Θ(n)` repitiendo el contador de cada clave.
 *
 * `IntArray` es la secuencia plana elegida: acceso y escritura indexados en tiempo constante y
 * sin boxeo, que es lo que las cotas de referencia suponen.
 *
 * Superficie de prueba (no es API de dominio adicional): [heapBuild], [siftDown] y las ayudas del
 * árbol son `internal` para que la suite verifique las invariantes. Una llamada inválida devuelve
 * `null` sin mutar la estructura.
 */
object EfficientSort {

    private fun swap(arr: IntArray, i: Int, j: Int) {
        val temp = arr[i]
        arr[i] = arr[j]
        arr[j] = temp
    }

    // ===== Quick Sort: Hoare con pivote central =====

    /**
     * Partición de Hoare. Devuelve una frontera `j` con `low <= j < high`, no la posición final
     * del pivote.
     */
    private fun partition(arr: IntArray, low: Int, high: Int): Int {
        val pivot = arr[low + ((high - low) shr 1)]
        var i = low
        var j = high
        while (true) {
            while (i < high && arr[i] < pivot) i++
            while (j > low && arr[j] > pivot) j--
            if (i >= j) return j
            swap(arr, i, j)
            i++
            j--
        }
    }

    /** Recurre solo la partición menor e itera la mayor: pila `O(log n)`. */
    private fun quickSortHelper(arr: IntArray, low: Int, high: Int) {
        var lo = low
        var hi = high
        while (lo < hi) {
            val p = partition(arr, lo, hi)
            if (p - lo < hi - p - 1) {
                quickSortHelper(arr, lo, p)
                lo = p + 1
            } else {
                quickSortHelper(arr, p + 1, hi)
                hi = p
            }
        }
    }

    /** Hoare con pivote central. Ordena in-place y devuelve la misma secuencia. */
    fun quickSort(arr: IntArray?): IntArray? {
        if (arr == null) return null
        if (arr.size <= 1) return arr
        quickSortHelper(arr, 0, arr.size - 1)
        return arr
    }

    // ===== Merge Sort: división a la mitad y fusión estable =====

    /** Fusiona dos secuencias ordenadas; la izquierda gana en igualdad. */
    private fun merge(left: IntArray, right: IntArray): IntArray {
        val result = IntArray(left.size + right.size)
        var i = 0
        var j = 0
        var k = 0
        while (i < left.size && j < right.size) {
            if (left[i] <= right[j]) {
                result[k++] = left[i++]
            } else {
                result[k++] = right[j++]
            }
        }
        while (i < left.size) {
            result[k++] = left[i++]
        }
        while (j < right.size) {
            result[k++] = right[j++]
        }
        return result
    }

    /** Reconstruye por niveles; la copia base cubre los tamaños cero y uno. */
    private fun mergeSortCopy(arr: IntArray): IntArray {
        if (arr.size <= 1) return arr.copyOf()
        val mid = arr.size / 2
        return merge(
            mergeSortCopy(arr.copyOfRange(0, mid)),
            mergeSortCopy(arr.copyOfRange(mid, arr.size)),
        )
    }

    /** Devuelve una secuencia nueva y preserva la entrada, incluso para cero o un elemento. */
    fun mergeSort(arr: IntArray?): IntArray? {
        if (arr == null) return null
        return mergeSortCopy(arr)
    }

    // ===== Heap Sort: max-heap plano con sift_down iterativo =====

    /** Sift-down iterativo; requiere `0 <= root < n <= arr.size`. */
    private fun siftDownImpl(arr: IntArray, n: Int, root: Int) {
        var current = root
        val half = n / 2
        while (current < half) {
            var largest = current
            val left = 2 * current + 1
            if (arr[left] > arr[largest]) largest = left
            if (left + 1 < n && arr[left + 1] > arr[largest]) largest = left + 1
            if (largest == current) return
            swap(arr, current, largest)
            current = largest
        }
    }

    /**
     * Construcción bottom-up en `O(n)` sobre la secuencia recibida; devuelve la misma secuencia
     * para que la prueba pueda verificar el heap tras cada extracción.
     */
    internal fun heapBuild(arr: IntArray?): IntArray? {
        if (arr == null) return null
        val n = arr.size
        if (n > 1) {
            for (i in n / 2 - 1 downTo 0) siftDownImpl(arr, n, i)
        }
        return arr
    }

    /**
     * Repara el subárbol con raíz `root` dentro del heap activo `[0, n)`.
     *
     * Requiere `0 <= root < n <= arr.size`. Una llamada inválida devuelve `null` sin mutar la
     * secuencia.
     */
    internal fun siftDown(arr: IntArray?, n: Int, root: Int): IntArray? {
        if (arr == null || n <= 0 || n > arr.size || root < 0 || root >= n) return null
        siftDownImpl(arr, n, root)
        return arr
    }

    /** Max-heap plano. Ordena in-place y devuelve la misma secuencia. */
    fun heapSort(arr: IntArray?): IntArray? {
        if (arr == null) return null
        if (arr.size <= 1) return arr
        heapBuild(arr)
        for (end in arr.size - 1 downTo 1) {
            swap(arr, 0, end)
            siftDownImpl(arr, end, 0)
        }
        return arr
    }

    // ===== Red-Black Tree Sort: LLRB 2-3 con contador =====

    /** `null` es la hoja conceptual negra: [isRed] es falso y no se leen campos. */
    private fun isRed(node: RedBlackNode?): Boolean = node != null && node.color == Color.RED

    private fun opposite(color: Color): Color = if (color == Color.RED) Color.BLACK else Color.RED

    /** Rotación izquierda; transfiere el color del enlace y devuelve la nueva raíz. */
    private fun rotateLeft(node: RedBlackNode): RedBlackNode {
        val child = requireNotNull(node.right) { "rotateLeft requires a red right child" }
        node.right = child.left
        child.left = node
        child.color = node.color
        node.color = Color.RED
        return child
    }

    /** Rotación derecha; transfiere el color del enlace y devuelve la nueva raíz. */
    private fun rotateRight(node: RedBlackNode): RedBlackNode {
        val child = requireNotNull(node.left) { "rotateRight requires a red left child" }
        node.left = child.right
        child.right = node
        child.color = node.color
        node.color = Color.RED
        return child
    }

    /** Cambia el color del nodo y de sus dos hijos rojos. */
    private fun flipColors(node: RedBlackNode) {
        node.color = opposite(node.color)
        val left = requireNotNull(node.left) { "flipColors requires a red left child" }
        val right = requireNotNull(node.right) { "flipColors requires a red right child" }
        left.color = opposite(left.color)
        right.color = opposite(right.color)
    }

    /**
     * Inserta reparando con las tres reglas en orden: girar a la izquierda si hay un enlace rojo
     * a la derecha, girar a la derecha si hay dos rojos seguidos a la izquierda y cambiar colores
     * si ambos hijos son rojos. Puede devolver una raíz roja; la inserción completa la ennegrece.
     */
    internal fun llrbInsert(node: RedBlackNode?, value: Int): RedBlackNode? = insertNode(node, value)

    private fun insertNode(node: RedBlackNode?, value: Int): RedBlackNode {
        if (node == null) return RedBlackNode(value)
        if (value < node.key) {
            node.left = insertNode(node.left, value)
        } else if (value > node.key) {
            node.right = insertNode(node.right, value)
        } else {
            node.count += 1
        }
        var root = node
        if (isRed(root.right) && !isRed(root.left)) root = rotateLeft(root)
        if (isRed(root.left) && isRed(root.left?.left)) root = rotateRight(root)
        if (isRed(root.left) && isRed(root.right)) flipColors(root)
        return root
    }

    /** Recorre in-order y añade cada clave `count` veces: emisión `Θ(n)`. */
    internal fun appendInOrder(node: RedBlackNode?, result: MutableList<Int>): MutableList<Int> {
        if (node == null) return result
        appendInOrder(node.left, result)
        repeat(node.count) { result.add(node.key) }
        appendInOrder(node.right, result)
        return result
    }

    /** Inserta en un LLRB con contador, recorre in-order y devuelve una secuencia nueva. */
    fun redBlackTreeSort(arr: IntArray?): IntArray? {
        if (arr == null) return null
        var root: RedBlackNode? = null
        for (value in arr) {
            val inserted = insertNode(root, value)
            inserted.color = Color.BLACK
            root = inserted
        }
        return appendInOrder(root, mutableListOf()).toIntArray()
    }
}

internal enum class Color {
    RED,
    BLACK,
}

/** Nodo propio del módulo. `count` es la multiplicidad de la clave. */
internal class RedBlackNode(val key: Int) {
    var count: Int = 1
    var color: Color = Color.RED
    var left: RedBlackNode? = null
    var right: RedBlackNode? = null
}

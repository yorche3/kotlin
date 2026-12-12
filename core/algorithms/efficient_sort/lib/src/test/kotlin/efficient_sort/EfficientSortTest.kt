package efficient_sort

import io.kotest.assertions.withClue
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

// Casos de prueba de la especificación 08_Efficient_Sort.md (11 filas).
//
// Ausencia: `IntArray?` admite `null`; el indicador de fallo es `null`, distinto de
// `[]`, `[0]` y `[-1]`. Vía A: la suite accede a los helpers `internal` del módulo.
private data class SortCase(
    val name: String,
    val inputs: List<IntArray>,
    val outputs: List<IntArray>,
)

private val sortCases = listOf(
    SortCase("unordered sequence", listOf(intArrayOf(12, 11, 13, 5, 6, 7)), listOf(intArrayOf(5, 6, 7, 11, 12, 13))),
    SortCase("sequence with duplicates", listOf(intArrayOf(4, 10, 3, 5, 1, 4)), listOf(intArrayOf(1, 3, 4, 4, 5, 10))),
    SortCase("all equal", listOf(intArrayOf(5, 5, 5)), listOf(intArrayOf(5, 5, 5))),
    SortCase("ascending", listOf(intArrayOf(1, 2, 3, 4, 5)), listOf(intArrayOf(1, 2, 3, 4, 5))),
    SortCase("reverse-ordered sequence", listOf(intArrayOf(9, 8, 7, 6, 5, 4)), listOf(intArrayOf(4, 5, 6, 7, 8, 9))),
    SortCase(
        "odd and even sized sequences",
        listOf(intArrayOf(3, 1, 2), intArrayOf(4, 2, 1, 3)),
        listOf(intArrayOf(1, 2, 3), intArrayOf(1, 2, 3, 4)),
    ),
    SortCase("sequence with negatives", listOf(intArrayOf(0, -5, 7, -2, 3)), listOf(intArrayOf(-5, -2, 0, 3, 7))),
    SortCase(
        "two elements",
        listOf(intArrayOf(2, 1), intArrayOf(1, 2), intArrayOf(1, 1)),
        listOf(intArrayOf(1, 2), intArrayOf(1, 2), intArrayOf(1, 1)),
    ),
    SortCase("repeated negatives", listOf(intArrayOf(-1, 0, -1)), listOf(intArrayOf(-1, -1, 0))),
    SortCase(
        "single element and empty",
        listOf(intArrayOf(1), intArrayOf()),
        listOf(intArrayOf(1), intArrayOf()),
    ),
)

private class SortSubject(
    val name: String,
    val sort: (IntArray?) -> IntArray?,
    val inPlace: Boolean,
)

private val sortSubjects = listOf(
    SortSubject("quickSort", EfficientSort::quickSort, true),
    SortSubject("heapSort", EfficientSort::heapSort, true),
    SortSubject("mergeSort", EfficientSort::mergeSort, false),
    SortSubject("redBlackTreeSort", EfficientSort::redBlackTreeSort, false),
)

// Ejecutor compartido: cada caso opera sobre copias aisladas de los fixtures.
private fun runSortCases(subject: SortSubject) {
    sortCases.forEach { case ->
        case.inputs.indices.forEach { index ->
            val standardInput = case.inputs[index].copyOf()
            val standardOutput = case.outputs[index]
            val label = "${subject.name} should sort ${case.name} #${index + 1}"
            val result = subject.sort(standardInput)

            withClue("$label (result present)") { result shouldNotBe null }
            withClue("$label (order and length)") { result!!.toList() shouldBe standardOutput.toList() }
            withClue("$label (frequencies)") {
                result!!.toList().groupingBy { it }.eachCount() shouldBe
                    case.inputs[index].toList().groupingBy { it }.eachCount()
            }
            if (subject.inPlace) {
                withClue("$label (same container, contains output)") {
                    result!!.shouldBeSameInstanceAs(standardInput)
                    standardInput.toList() shouldBe standardOutput.toList()
                }
            } else {
                withClue("$label (input preserved, other container)") {
                    standardInput.toList() shouldBe case.inputs[index].toList()
                    (result === standardInput) shouldBe false
                }
            }
        }
    }
}

private fun assertHeapProperty(arr: IntArray, size: Int, label: String) {
    for (parent in 0 until size) {
        val left = 2 * parent + 1
        val right = left + 1
        if (left < size) withClue("$label: parent $parent >= left child") { (arr[parent] >= arr[left]) shouldBe true }
        if (right < size) withClue("$label: parent $parent >= right child") { (arr[parent] >= arr[right]) shouldBe true }
    }
}

private fun assertSortedSuffix(arr: IntArray, active: Int, label: String) {
    for (i in active until arr.size - 1) {
        withClue("$label: suffix sorted at $i") { (arr[i] <= arr[i + 1]) shouldBe true }
    }
    if (active in 1 until arr.size) {
        val prefixMax = arr.take(active).max()
        withClue("$label: prefix <= suffix") { (prefixMax <= arr[active]) shouldBe true }
    }
}

private data class TreeCheck(val blackHeight: Int, val count: Int)

private fun checkNode(node: RedBlackNode?, low: Int?, high: Int?, label: String): TreeCheck {
    if (node == null) return TreeCheck(1, 0)
    withClue("$label: BST order within ancestor bounds at ${node.key}") {
        if (low != null) (node.key > low) shouldBe true
        if (high != null) (node.key < high) shouldBe true
    }
    withClue("$label: positive count at ${node.key}") { (node.count > 0) shouldBe true }
    if (node.color == Color.RED) {
        withClue("$label: no red-red link at ${node.key}") {
            (node.left?.color == Color.RED) shouldBe false
            (node.right?.color == Color.RED) shouldBe false
        }
    }
    withClue("$label: no right-leaning red link at ${node.key}") {
        (node.right?.color == Color.RED) shouldBe false
    }
    val left = checkNode(node.left, low, node.key, label)
    val right = checkNode(node.right, node.key, high, label)
    withClue("$label: equal black height at ${node.key}") { left.blackHeight shouldBe right.blackHeight }
    return TreeCheck(left.blackHeight + if (node.color == Color.BLACK) 1 else 0, left.count + right.count + node.count)
}

private fun insertAndCheck(values: IntArray, name: String) {
    var root: RedBlackNode? = null
    values.forEachIndexed { index, value ->
        root = EfficientSort.llrbInsert(root, value)
        root?.color = Color.BLACK
        val label = "llrbInsert should keep invariants for $name after inserting $value (#${index + 1})"
        withClue("$label (root present and black)") { root?.color shouldBe Color.BLACK }
        withClue("$label (count sum)") { checkNode(root, null, null, label).count shouldBe index + 1 }
    }
    val emitted = mutableListOf<Int>()
    EfficientSort.appendInOrder(root, emitted)
    withClue("appendInOrder should emit $name sorted") { emitted shouldBe values.sorted() }
}

class EfficientSortTest : StringSpec({

    sortSubjects.forEach { subject ->
        "${subject.name} sorts every case with ownership rules" { runSortCases(subject) }

        "${subject.name} returns null for absent input, distinct from [], [0] and [-1]" {
            val absentInput: IntArray? = null
            withClue("${subject.name} should return absent for absent input") {
                subject.sort(absentInput) shouldBe null
            }
            listOf(intArrayOf(), intArrayOf(0), intArrayOf(-1)).forEach { present ->
                withClue("${subject.name} should return a present result for ${present.toList()}") {
                    subject.sort(present.copyOf())?.toList() shouldBe present.toList()
                }
            }
        }
    }

    "heap keeps heap property after build and each extraction" {
        listOf(
            intArrayOf(12, 11, 13, 5, 6, 7),
            intArrayOf(4, 10, 3, 5, 1, 4, 9),
            intArrayOf(3, 1, 2, 4),
            intArrayOf(0, -5, 7, -2, 3),
        ).forEach { standardInput ->
            val arr = standardInput.copyOf()
            val name = "heap ${standardInput.toList()}"
            EfficientSort.heapBuild(arr)
            assertHeapProperty(arr, arr.size, "$name after build")
            arr.toList().sorted() shouldBe standardInput.toList().sorted()
            for (end in arr.size - 1 downTo 1) {
                val top = arr[0]
                arr[0] = arr[end]
                arr[end] = top
                EfficientSort.siftDown(arr, end, 0)
                assertHeapProperty(arr, end, "$name after extraction to $end")
                assertSortedSuffix(arr, end, "$name after extraction to $end")
            }
            withClue("$name should end sorted") { arr.toList() shouldBe standardInput.toList().sorted() }
        }
    }

    "red-black tree keeps invariants after each insertion" {
        listOf(
            "[1, 2]" to intArrayOf(1, 2),
            "[3, 2, 1]" to intArrayOf(3, 2, 1),
            "[3, 1, 2]" to intArrayOf(3, 1, 2),
            "[1..7]" to intArrayOf(1, 2, 3, 4, 5, 6, 7),
            "[7..1]" to intArrayOf(7, 6, 5, 4, 3, 2, 1),
            "[2, 2, 1, 3, 2]" to intArrayOf(2, 2, 1, 3, 2),
        ).forEach { (name, values) -> insertAndCheck(values, name) }
    }

    "red-black tree counts duplicates in a single node" {
        var root: RedBlackNode? = null
        intArrayOf(2, 2, 1, 3, 2).forEach { root = EfficientSort.llrbInsert(root, it) }
        root?.color = Color.BLACK
        root?.key shouldBe 2
        root?.count shouldBe 3
    }
})

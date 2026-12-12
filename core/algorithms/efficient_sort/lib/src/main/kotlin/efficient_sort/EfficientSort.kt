package efficient_sort

object EfficientSort {
    fun quickSort(arr: IntArray?): IntArray? = null

    fun mergeSort(arr: IntArray?): IntArray? = null

    fun heapSort(arr: IntArray?): IntArray? = null

    fun redBlackTreeSort(arr: IntArray?): IntArray? = null

    internal fun heapBuild(arr: IntArray) {}

    internal fun siftDown(arr: IntArray, n: Int, root: Int) {}

    internal fun llrbInsert(node: RedBlackNode?, value: Int): RedBlackNode? = null

    internal fun appendInOrder(node: RedBlackNode?, result: MutableList<Int>) {}
}

internal enum class Color {
    RED,
    BLACK,
}

internal class RedBlackNode(val key: Int) {
    var count: Int = 1
    var color: Color = Color.RED
    var left: RedBlackNode? = null
    var right: RedBlackNode? = null
}

fun <T> T.print(): T = also { println(it) }

fun <T> T.print(label: String): T = also { println("$label = $it") }

package juniar.nicolas.pokelens.core.common

fun interface TransactionRunner {
    suspend operator fun invoke(block: suspend () -> Unit)
}

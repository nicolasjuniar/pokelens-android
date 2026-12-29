package juniar.nicolas.pokelens.core.common

/**
 * Abstraction over Room's `withTransaction`, so repository/mediator logic stays pure-JVM
 * testable with `TransactionRunner { block -> block() }` instead of Robolectric.
 */
fun interface TransactionRunner {
    suspend operator fun invoke(block: suspend () -> Unit)
}

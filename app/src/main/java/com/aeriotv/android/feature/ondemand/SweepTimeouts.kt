package com.aeriotv.android.feature.ondemand

/**
 * How the catalog refresh treats a group whose page timed out.
 *
 * A group the server does not answer within the 60 s request timeout used to be tried three times
 * with backoff, over three minutes, and because a failed page keeps the refresh open, the next
 * launches resumed it and waited again. A server that took 60 s without answering will not answer
 * a second later, so the group is now tried once per refresh and then set aside: its stored titles
 * are kept, the rest of the refresh can finish, and the next refresh tries it once more.
 */
object SweepTimeouts {

    /**
     * The server took the request and never answered it. A connect timeout is not one of these:
     * then the whole server is out of reach, every group would fail alike, and setting them all
     * aside would close the refresh as if it had finished.
     */
    fun isTimeout(t: Throwable): Boolean {
        val chain = generateSequence(t) { it.cause?.takeIf { cause -> cause !== it } }.take(8).toList()
        if (chain.any { it is io.ktor.client.network.sockets.ConnectTimeoutException }) return false
        return chain.any {
            it is io.ktor.client.plugins.HttpRequestTimeoutException ||
                it is io.ktor.client.network.sockets.SocketTimeoutException ||
                it is java.net.SocketTimeoutException
        }
    }

    /** The lane's failure count after a failed page: a timeout gives the lane up for this refresh at once. */
    fun failuresAfter(previous: Int, timedOut: Boolean, giveUpAt: Int): Int =
        if (timedOut) maxOf(previous + 1, giveUpAt) else previous + 1
}

/** Thrown by the page fetch when the page timed out, so the lane is set aside without more tries. */
class LanePageTimedOut(cause: Throwable) : Exception(cause)

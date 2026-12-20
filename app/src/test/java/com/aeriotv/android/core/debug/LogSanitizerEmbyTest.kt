package com.aeriotv.android.core.debug

import org.junit.Assert.assertFalse
import org.junit.Test

class LogSanitizerEmbyTest {
    @Test fun `Emby tokens and passwords never reach a log`() {
        val lines = listOf(
            "X-Emby-Token: s3cretvalue",
            "X-Emby-Authorization: MediaBrowser Client=\"AerioTV\", Token=\"s3cretvalue\"",
            "GET http://h:8096/emby/Items?api_key=s3cretvalue&a=1",
            "GET http://h:8096/emby/Items?X-Emby-Token=s3cretvalue",
            """{"AccessToken":"s3cretvalue","ServerId":"x"}""",
            """{"Username":"alex","Pw":"s3cretvalue"}""",
        )
        for (line in lines) assertFalse(line, LogSanitizer.redact(line).contains("s3cretvalue"))
    }
}

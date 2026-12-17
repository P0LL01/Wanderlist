package com.etraveli.wanderlist.testutil

import androidx.annotation.StringRes
import androidx.test.platform.app.InstrumentationRegistry

/**
 * The text of a string resource, in the language of the phone.
 * Tests look texts up like the app does instead of writing "Retry" in the test:
 * then the test still passes when someone fixes a typo in strings.xml, and on a phone set to Greek.
 */
fun string(@StringRes id: Int, vararg args: Any): String =
    InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

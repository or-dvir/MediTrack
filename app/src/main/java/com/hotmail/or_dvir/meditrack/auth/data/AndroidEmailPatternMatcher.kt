package com.hotmail.or_dvir.meditrack.auth.data

import android.util.Patterns
import com.hotmail.or_dvir.meditrack.auth.domain.EmailPatternMatcher

class AndroidEmailPatternMatcher : EmailPatternMatcher {
    override fun matches(email: String): Boolean = Patterns.EMAIL_ADDRESS.matcher(email).matches()
}

package com.pedro.srt

import com.pedro.srt.srt.isMediaMtxPublish
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaMtxStreamIdTest {
  @Test
  fun onlyMediaMtxStreamIdsRestartTheKlvSequence() {
    assertTrue(isMediaMtxPublish("publish:cam:user:pass"))
    assertTrue(isMediaMtxPublish("#!::m=publish,r=cam"))
    assertFalse(isMediaMtxPublish(""))
    assertFalse(isMediaMtxPublish("cam"))
    assertFalse(isMediaMtxPublish("read:cam"))
  }
}

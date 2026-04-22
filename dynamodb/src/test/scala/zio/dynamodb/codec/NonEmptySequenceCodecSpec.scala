package zio.dynamodb.codec

import zio.test._

// TODO: PoC - NonEmptySequenceCodecSpec depends on zio-prelude's NonEmptySet which we can't derive
// Schema for with zio-blocks-schema, and NonEmptyChunk may also need special handling.

object NonEmptySequenceCodecSpec extends ZIOSpecDefault {

  override def spec: Spec[zio.test.TestEnvironment, Any] =
    suite("NonEmptySequence codecs (disabled)")(
    )
}

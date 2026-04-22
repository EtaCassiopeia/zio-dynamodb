package zio.dynamodb.codec

import zio.test.ZIOSpecDefault

// TODO: PoC - DynamicCodecSpec depends on zio-schema's DynamicValue, StandardType, TypeId,
// and Schema.dynamicValue which don't exist in zio-blocks-schema.

object DynamicCodecSpec extends ZIOSpecDefault with CodecTestFixtures {

  override def spec = suite("DynamicCodec Suite (disabled)")(
  )
}

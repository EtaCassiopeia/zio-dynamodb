package zio.dynamodb.codec

import zio.test.{ Spec, TestEnvironment, ZIOSpecDefault }

// TODO: PoC - JsonAstSerdeSpec depends on zio.schema.codec.json.schemaJson which comes from zio-schema-json.
// This needs a zio-blocks-schema equivalent.

object JsonAstSerdeSpec extends ZIOSpecDefault {

  override def spec: Spec[TestEnvironment, Any] =
    suite("JsonAstSerdeSpec (disabled)")(
    )
}

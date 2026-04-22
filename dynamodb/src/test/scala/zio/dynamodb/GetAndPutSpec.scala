package zio.dynamodb

import zio.test.{ assertTrue, ZIOSpecDefault }
import zio.test.Spec

// TODO: PoC - GetAndPutSpec depends on ProjectionExpression.accessors (for type-safe get/put),
// Invoice model (commented out in models.scala), and Schema.CaseClass* type annotations.
// All of these need to be redesigned for zio-blocks-schema.

object GetAndPutSpec extends ZIOSpecDefault {

  override def spec: Spec[Environment, Any] =
    suite("get and put suite (disabled)")(
    )
}

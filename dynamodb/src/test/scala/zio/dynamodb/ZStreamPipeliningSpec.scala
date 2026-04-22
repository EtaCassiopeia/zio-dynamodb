package zio.dynamodb

import zio.test.{ ZIOSpecDefault }
import zio.test.Spec

// TODO: PoC - ZStreamPipeliningSpec depends on ProjectionExpression.accessors and Schema.CaseClass*
// type annotations which don't exist in zio-blocks-schema.

object ZStreamPipeliningSpec extends ZIOSpecDefault {

  override def spec: Spec[Environment, Any] =
    suite("ZStream piplelining suite (disabled)")(
    )
}

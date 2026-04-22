package zio.dynamodb

import zio.blocks.schema.Schema
import zio.blocks.schema.dynamodb.{DynamoDB, DynamoDBCodec}
import zio.dynamodb.DynamoDBError.ItemError
import software.amazon.awssdk.services.dynamodb.model.{AttributeValue => AwsAttributeValue}

private[dynamodb] object Codec {

  def encoder[A](schema: Schema[A]): Encoder[A] = {
    val codec: DynamoDBCodec[A] = DynamoDB.codec[A](using schema)
    (a: A) => {
      val awsMap = new java.util.HashMap[Predef.String, AwsAttributeValue]()
      codec.encode(a, awsMap)
      AttributeValueBridge.awsSdkToAvMap(awsMap)
    }
  }

  def decoder[A](schema: Schema[A]): Decoder[A] = {
    val codec: DynamoDBCodec[A] = DynamoDB.codec[A](using schema)
    (av: AttributeValue) =>
      av match {
        case avMap: AttributeValue.Map =>
          val awsMap = AttributeValueBridge.avMapToAwsSdk(avMap)
          codec.decode(awsMap).left.map(e => ItemError.DecodingError(e.getMessage))
        case other =>
          val awsAv = AttributeValueBridge.toAwsSdk(other)
          codec.decodeValue(awsAv).left.map(e => ItemError.DecodingError(e.getMessage))
      }
  }

}

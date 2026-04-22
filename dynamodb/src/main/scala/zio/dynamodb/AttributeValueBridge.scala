package zio.dynamodb

import software.amazon.awssdk.services.dynamodb.model.{AttributeValue => AwsAttributeValue}
import software.amazon.awssdk.core.SdkBytes

import scala.jdk.CollectionConverters.*

private[dynamodb] object AttributeValueBridge {

  def toAwsSdk(av: AttributeValue): AwsAttributeValue = av match {
    case AttributeValue.String(value) =>
      AwsAttributeValue.builder().s(value).build()
    case AttributeValue.Number(value) =>
      AwsAttributeValue.builder().n(value.bigDecimal.toPlainString).build()
    case AttributeValue.Binary(value) =>
      AwsAttributeValue.builder().b(SdkBytes.fromByteArray(value.toArray)).build()
    case AttributeValue.Bool(value) =>
      AwsAttributeValue.builder().bool(value).build()
    case AttributeValue.Null =>
      AwsAttributeValue.builder().nul(true).build()
    case AttributeValue.List(value) =>
      val items = new java.util.ArrayList[AwsAttributeValue]()
      value.foreach(v => items.add(toAwsSdk(v)))
      AwsAttributeValue.builder().l(items).build()
    case AttributeValue.Map(value) =>
      val map = new java.util.HashMap[Predef.String, AwsAttributeValue]()
      value.foreach { case (AttributeValue.String(k), v) => map.put(k, toAwsSdk(v)) }
      AwsAttributeValue.builder().m(map).build()
    case AttributeValue.StringSet(value) =>
      AwsAttributeValue.builder().ss(value.toSeq.asJava).build()
    case AttributeValue.NumberSet(value) =>
      AwsAttributeValue.builder().ns(value.map(_.bigDecimal.toPlainString).toSeq.asJava).build()
    case AttributeValue.BinarySet(value) =>
      AwsAttributeValue.builder().bs(value.map(b => SdkBytes.fromByteArray(b.toArray)).toSeq.asJava).build()
  }

  def fromAwsSdk(av: AwsAttributeValue): AttributeValue = {
    if (av.s() != null) AttributeValue.String(av.s())
    else if (av.n() != null) AttributeValue.Number(BigDecimal(av.n()))
    else if (av.bool() != null) AttributeValue.Bool(av.bool().booleanValue())
    else if (av.nul() != null && av.nul().booleanValue()) AttributeValue.Null
    else if (av.b() != null) AttributeValue.Binary(Iterable.from(av.b().asByteArray()))
    else if (av.hasSs) AttributeValue.StringSet(av.ss().asScala.toSet)
    else if (av.hasNs) AttributeValue.NumberSet(av.ns().asScala.map(BigDecimal(_)).toSet)
    else if (av.hasBs) AttributeValue.BinarySet(av.bs().asScala.map(b => Iterable.from(b.asByteArray())))
    else if (av.hasL) AttributeValue.List(av.l().asScala.map(fromAwsSdk))
    else if (av.hasM) AttributeValue.Map(av.m().asScala.map { case (k, v) => (AttributeValue.String(k), fromAwsSdk(v)) }.toMap)
    else AttributeValue.Null
  }

  /** Convert an internal AttributeValue.Map to AWS SDK map (for passing to our DynamoDBCodec) */
  def avMapToAwsSdk(avMap: AttributeValue.Map): java.util.Map[Predef.String, AwsAttributeValue] = {
    val result = new java.util.HashMap[Predef.String, AwsAttributeValue](avMap.value.size)
    avMap.value.foreach { case (AttributeValue.String(k), v) => result.put(k, toAwsSdk(v)) }
    result
  }

  /** Convert an AWS SDK map to an internal AttributeValue.Map (from our DynamoDBCodec output) */
  def awsSdkToAvMap(map: java.util.Map[Predef.String, AwsAttributeValue]): AttributeValue.Map = {
    val builder = scala.collection.immutable.Map.newBuilder[AttributeValue.String, AttributeValue]
    map.forEach { (k, v) => builder += (AttributeValue.String(k) -> fromAwsSdk(v)) }
    AttributeValue.Map(builder.result())
  }
}

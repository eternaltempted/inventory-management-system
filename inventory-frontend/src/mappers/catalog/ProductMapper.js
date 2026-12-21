import DateFormatter from "../../util/DateFormatter";

/**
 * Клас для перетворення отриманих даних з серверної частини в різні формати
 */
export default class ProductMapper {
  static toTableRows(products) {
    return products.map((product) => [
      product.id,
      product.sku,
      product.name,
      product.description,
      product.categoryTitle,
      product.unitMeasureName,
      product.unitPrice,
    ]);
  }

  static toFormData(product = {}) {
    return {
      sku: product.sku ?? "",
      name: product.name ?? "",
      description: product.description ?? "",
      categoryId: String(product.categoryId ?? ""),
      unitMeasureId: String(product.unitMeasureId ?? ""),
      unitPrice: product.unitPrice ?? "",
      abcClassification: product.abcClassification ?? null,
      isFragile: product.isFragile ?? false,
      containsToxicSubstance: product.containsToxicSubstance ?? false,
      isTemperatureSensitive: product.isTemperatureSensitive ?? false,
      requiresExpiryControl: product.requiresExpiryControl ?? false,
    };
  }

  static toCreateRequest(data) {
    return {
      sku: data.sku,
      name: data.name,
      description: data.description || null,
      unitMeasureId: Number(data.unitMeasureId),
      categoryId: Number(data.categoryId),
      unitPrice: Number(data.unitPrice),
      abcClassification: data.abcClassification,
      isFragile: data.isFragile,
      containsToxicSubstance: data.containsToxicSubstance,
      isTemperatureSensitive: data.isTemperatureSensitive,
      requiresExpiryControl: data.requiresExpiryControl,
    };
  }

  static toEditRequest(data) {
    return {
      sku: data.sku,
      name: data.name,
      description: data.description || null,
      unitMeasureId: Number(data.unitMeasureId),
      categoryId: Number(data.categoryId),
      unitPrice: Number(data.unitPrice),
      abcClassification: data.abcClassification,
      isFragile: data.isFragile,
      containsToxicSubstance: data.containsToxicSubstance,
      isTemperatureSensitive: data.isTemperatureSensitive,
      requiresExpiryControl: data.requiresExpiryControl,
    };
  }

  static toViewRequest(data) {
    return {
      id: data.id,
      name: data.name,
      sku: data.sku,
      description: data.description,
      unitMeasureName: data.unitMeasureName,
      categoryTitle: data.categoryTitle,
      unitPrice: data.unitPrice,
      abcClassification: data.abcClassification,
      isFragile: data.isFragile,
      containsToxicSubstance: data.containsToxicSubstance,
      isTemperatureSensitive: data.isTemperatureSensitive,
      requiresExpiryControl: data.requiresExpiryControl,
      createdAt: DateFormatter.formatDateTime(data.createdAt),
      createdBy: data.createdByEmail,
      updatedAt: DateFormatter.formatDateTime(data.updatedAt),
      updatedBy: data.updatedByEmail,
    };
  }
}

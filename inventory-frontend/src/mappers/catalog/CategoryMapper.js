import DateFormatter from "../../util/DateFormatter";

/**
 * Клас для перетворення отриманих даних з серверної частини в різні формати
 */
export default class CategoryMapper {
  static from(categories) {
    return categories.map((category) => ({
      id: category.id,
      title: category.title,
    }));
  }

  static toTableRows(categories) {
    return categories.map((category) => [
      category.id,
      category.title,
      DateFormatter.formatDateTime(category.createdAt),
      category.createdByEmail,
    ]);
  }

  static toFormData(category = {}) {
    return {
      title: category.title,
    };
  }

  static toCreateRequest(data) {
    return {
      title: data.title,
    };
  }

  static toEditRequest(data) {
    return {
      title: data.title,
    };
  }

  static toViewRequest(data) {
    return {
      id: data.id,
      categoryTitle: data.title,
      createdAt: DateFormatter.formatDateTime(data.createdAt),
      createdBy: data.createdBy,
    };
  }
}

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
      category.createdAt,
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
      createdAt: data.createdAt,
      createdBy: data.createdBy,
    };
  }
}

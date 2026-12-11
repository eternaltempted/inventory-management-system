export default class CategoryMapper {
  static from(categories) {
    return categories.map((category) => ({
      id: category.id,
      title: category.title,
    }));
  }
}

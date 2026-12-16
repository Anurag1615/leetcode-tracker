public class CopyFactory {
  record Document(String id, String text) {
    static Document newDraftFrom(Document source, String newId) {
      if (source.id().equals(newId)) throw new IllegalArgumentException("Duplicate ID");
      return new Document(newId, source.text());
    }
  }
  public static void main(String[] args) {
    var template = new Document("template", "Hello");
    System.out.println(Document.newDraftFrom(template, "draft-1"));
  }
}
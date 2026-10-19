package starter.business;

public interface IDocumentService<T> {

    public byte[] run(T fileDTO);

}

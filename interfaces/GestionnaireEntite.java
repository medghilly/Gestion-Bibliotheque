package interfaces;

public interface GestionnaireEntite<T> {
    void ajouter(T entite) throws Exception;
    void modifier(String id, T entite) throws Exception;
    void supprimer(String id) throws Exception;
    T rechercher(String id) throws Exception;
}

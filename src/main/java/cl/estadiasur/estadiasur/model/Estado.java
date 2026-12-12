package cl.estadiasur.estadiasur.model;
//enum lista cerrada
//ordinal es la posciion y siguiente usa el orden para avanzar, tostring devuelve el texto
//en la base se guardaremos name
public enum Estado {
    DISPONIBLE("disponible"),
    RESERVADO("reservado"),
    EN_ESTADIA("En estadia"),
    FINALIZADO("finalizado");
    private final String etiqueta;

    Estado(String etiqueta){
        this.etiqueta= etiqueta;
    }
    public Estado siguiente(){
        Estado[] todos = values();
        return ordinal()< todos.length-1 ? todos[ordinal()+1] :this;
    }
    public boolean esUltimo(){
        return this == FINALIZADO;
    }
    @Override
    public String toString(){
        return etiqueta;
    }
}

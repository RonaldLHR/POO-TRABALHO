package barbearia.modelo;

/**
 * Exceção de regra de negócio. A interface captura e mostra a mensagem ao usuário.
 */
public class ValidacaoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}

package br.com.guskau.mybar.exception;

public class RequisicaoInvalidaException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 2692868676704807303L;
	
	public RequisicaoInvalidaException(String mensagem) {
		super(mensagem);
	}
	
}

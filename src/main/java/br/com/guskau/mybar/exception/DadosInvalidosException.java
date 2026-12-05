package br.com.guskau.mybar.exception;

public class DadosInvalidosException extends RuntimeException {
	/**
	 * 
	 */
	private static final long serialVersionUID = 8810721380569918764L;

	public DadosInvalidosException(String mensagem) {
		super(mensagem);
	}
}

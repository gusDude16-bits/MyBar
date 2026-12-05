package br.com.guskau.mybar.exception;

public class JaExisteException extends RuntimeException {
	/**
	 * 
	 */
	private static final long serialVersionUID = -4747578070328774050L;

	public JaExisteException(String mensagem) {
		super(mensagem);
	}
}

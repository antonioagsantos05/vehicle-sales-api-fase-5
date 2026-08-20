package br.com.fiap.vehicles.service;
public final class CpfValidator {
 private CpfValidator(){}
 public static String normalizeAndValidate(String value){String cpf=value==null?"":value.replaceAll("\\D","");if(cpf.length()!=11||cpf.chars().distinct().count()==1)throw new BusinessException(org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY,"CPF inválido.");for(int pos=9;pos<=10;pos++){int sum=0;for(int i=0;i<pos;i++)sum+=(cpf.charAt(i)-'0')*((pos+1)-i);int digit=((sum*10)%11)%10;if(digit!=cpf.charAt(pos)-'0')throw new BusinessException(org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY,"CPF inválido.");}return cpf;}
}

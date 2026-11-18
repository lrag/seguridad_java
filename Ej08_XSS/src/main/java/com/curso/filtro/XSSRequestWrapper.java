package com.curso.filtro;
import java.util.regex.Pattern;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import org.owasp.esapi.ESAPI;
import org.owasp.esapi.errors.IntrusionException;

//Esta clase extiende de HttpServletRequestWrapper que implementa
//HttpServletRequest, 
public class XSSRequestWrapper extends HttpServletRequestWrapper {

	//El objeto que creamos usamos el de la request para coger
	//por defecto sus valores
    public XSSRequestWrapper(HttpServletRequest servletRequest) {
        super(servletRequest);
    }

    //Gracias a la herencia podemos sobrescribir los metodos de la
    //clase request original, para así poder pasar los encoders
    //a los parametros
    @Override
    public String[] getParameterValues(String parameter) {
        String[] values = super.getParameterValues(parameter);

        if (values == null) {
            return null;
        }

        int count = values.length;
        String[] encodedValues = new String[count];
        for (int i = 0; i < count; i++) {
            encodedValues[i] = stripXSS(values[i]);
        }

        return encodedValues;
    }

    @Override
    public String getParameter(String parameter) {
        String value = super.getParameter(parameter);

        System.out.println(parameter+":"+value+":"+stripXSS(value));
        //Por supuesto podriamos seguir poniendo aqui en su lugar ESAPI
        //en vez de esta funcion que limpia javascript que hemos probado
        return stripXSS(value);
    }

    @Override
    public String getHeader(String name) {
        String value = super.getHeader(name);
        return stripXSS(value);
    }

    private String stripXSS(String value) {
        if (value != null) {
            //Si ESAPI detecta una codificacion multiple o mixta lanza
            //IntrusionException en vez de devolver un valor. No lo dejamos
            //propagar: seguimos con el valor original (sin canonicalizar)
            //para que las expresiones regulares de abajo se ejecuten igual
            //y se pueda ver como se comportan ellas solas ante la entrada
        	//
        	//Jamás existiría este try!!!
        	//
            try {
                value = ESAPI.encoder().canonicalize(value);
            } catch (IntrusionException e) {
                System.out.println("ESAPI canonicalize detecto una posible evasion por codificacion: " + e.getMessage());
            }

            //Este ejemplo sería otra alternativa al ESAPI para evitar el 
            //XSS, pasa todos los barridos necesarios para evitar la inyecccion
            
            // Avoid null characters
            value = value.replaceAll("\0", "");

            // Avoid anything between script tags, tolerant to attributes
            // in the opening tag (e.g. <script type="text/javascript">)
            Pattern scriptPattern = Pattern.compile("<script\\b[^>]*>[\\s\\S]*?</script\\s*>", Pattern.CASE_INSENSITIVE);
            value = scriptPattern.matcher(value).replaceAll("");

            // Avoid anything in a src='...', src="...", src=..., href='...',
            // href="...", href=... type of expression
            scriptPattern = Pattern.compile("(src|href)\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)", Pattern.CASE_INSENSITIVE);
            value = scriptPattern.matcher(value).replaceAll("");

            // Remove any lonesome </script> tag
            scriptPattern = Pattern.compile("</script>", Pattern.CASE_INSENSITIVE);
            value = scriptPattern.matcher(value).replaceAll("");

            // Remove any lonesome <script ...> tag
            scriptPattern = Pattern.compile("<script(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL);
            value = scriptPattern.matcher(value).replaceAll("");

            // Avoid eval(...), expression(...) and other common JS execution sinks
            scriptPattern = Pattern.compile("(eval|expression|setTimeout|setInterval|Function)\\s*\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL);
            value = scriptPattern.matcher(value).replaceAll("");

            // Avoid javascript:... expressions
            scriptPattern = Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE);
            value = scriptPattern.matcher(value).replaceAll("");

            // Avoid vbscript:... expressions
            scriptPattern = Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE);
            value = scriptPattern.matcher(value).replaceAll("");

            // Avoid onload= expressions
            scriptPattern = Pattern.compile("onload(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL);
            value = scriptPattern.matcher(value).replaceAll("");
            
        }
        return value;
    }
}





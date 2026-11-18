
function login(){	
	let parametros = "username="+$("#username").val()+"&password="+$("#password").val()
	
    $.ajax(	{ 
    	  'url'     : 'http://localhost:8080/SVAutenticacion',
          'type'    : 'post',
          'data'    : parametros ,
          'contentType' : 'application/x-www-form-urlencoded'
    	} )
    .done((body, textStatus, jqXHR ) => loginExito(jqXHR.getResponseHeader('Authorization')))	
	.fail(loginFallo)
}

function loginExito(authorization){
	//console.log(authorization)
	//podemos ver el token en www.jwt.io
	sessionStorage.setItem("jwt",authorization)
	window.location = "peliculas.html"
}

function loginFallo(){
	$("#mensaje").show()
}

$(inicializar);

function inicializar(){
	$("#mensaje").hide();
    $("#btnEntrar").click(login);
}

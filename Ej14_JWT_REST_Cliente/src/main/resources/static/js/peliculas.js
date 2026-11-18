
let headers = null
let url = 'http://localhost:8080/servicios/seguro/peliculas';
let peliculaSel;

function crearHeaders(){
	headers = {
		Authorization : sessionStorage.getItem("jwt")
	}
	console.log(headers)
}

function listarPeliculas(){	
	$.ajax(
    	{ 
    		'url'     : url,
    		'headers' : headers
    	}).
    done( rellenarTablaPeliculas ).
    fail( procesarError );    
}

function procesarError(error){
    console.log(error)
}

function rellenarTablaPeliculas(peliculas){

	modoInsercion()
	vaciarFormulario()
	
    $("#tablaPeliculas").html("")

    for(let a=0; a<peliculas.length; a++){
        let pelicula = peliculas[a];
        $("<tr>"+
			  "<td>"+pelicula.titulo+"</td>"+
			  "<td>"+pelicula.director+"</td>"+
			  "<td>"+pelicula.genero+"</td>"+
			  "<td>"+pelicula.year+"</td>"+
		  "</tr>").
		click(function(){
			seleccionarPelicula(pelicula.id); //<--
        }).
        appendTo("#tablaPeliculas")  
    }
}

function seleccionarPelicula(id){
    $.ajax( 
        { 'url' : url+'/'+id,
          'success' : rellenarFormulario,
  		  'headers' : headers } )
    modoSeleccion()
}

function rellenarFormulario(pelicula){

	peliculaSel = pelicula;
	
    $("#formulario [type=text]").each(
        function(){
            this.value = pelicula[this.id]
        }
    );
    //$("#titulo").val(pelicula.titulo)
    //$("#director").val(pelicula.director)
    //$("#genero").val(pelicula.genero)
    //$("#year").val(pelicula.year)
}

function insertarPelicula(){

    let pelicula = {};
    $("#formulario [type=text]").each(function(){
        pelicula[this.id] = this.value
    })
    
    //$.post
    $.ajax( { 'url'         : url,
			  'headers'     : headers,
              'success'     : listarPeliculas,
              'error'       : procesarError,
              'type'        : 'post',
              'contentType' : 'application/json; charset=UTF-8',
              'data'        : JSON.stringify(pelicula)
            } )
}

function modificarPelicula(){

    let pelicula = {};
    $("#formulario [type=text]").each(function(){
        pelicula[this.id] = this.value
    });
    pelicula.id = peliculaSel.id
    
    $.ajax( { 'url'         : url+"/"+peliculaSel.id,
     		  'headers'     : headers,
              'success'     : listarPeliculas,
              'error'       : procesarError,
              'type'        : 'put',
              'contentType' : 'application/json; charset=UTF-8',
              'data'        : JSON.stringify(pelicula)
            } )
}

function borrarPelicula(){
    $.ajax( { 'url'     : url+"/"+peliculaSel.id,
       		  'headers' : headers,
              'success' : listarPeliculas,
              'error'   : procesarError,
              'type'    : 'delete'
            } )
}

function vaciarFormulario(){
    $("#formulario [type=text]").val("")
    modoInsercion()	
}

function modoInsercion(){
    $("#btnInsertar").prop("disabled", false)
    $("#btnModificar").prop("disabled", true)
    $("#btnBorrar").prop("disabled", true)
}

function modoSeleccion(){
    $("#btnInsertar").prop("disabled", true)
    $("#btnModificar").prop("disabled", false)
    $("#btnBorrar").prop("disabled", false)
}

function salir(){
	sessionStorage.clear();
	window.location= "login.html"
}

$(inicializar);

function inicializar(){
    $("#btnInsertar").click(insertarPelicula)
    $("#btnModificar").click(modificarPelicula)
    $("#btnBorrar").click(borrarPelicula)
    $("#btnVaciar").click(vaciarFormulario)
    $("#btnSalir").click(salir)
    modoInsercion()
    crearHeaders()
    listarPeliculas() 
}

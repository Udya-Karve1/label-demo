$(document).ready(function(){
	getEnvPropertyData();
	editEnvPropertyRecord();
});
var envCategory=[];
var envTable=  $('#envPropertyTable').DataTable({order:[]});
function getEnvPropertyData() {
	envTable.clear();
	envTable.destroy();
	envTable=  $('#envPropertyTable').DataTable({
		initComplete: function () {
		     this.api().columns().every(function () {
		         var column = this;
		 
		         if (column.index() == 1) {  //Only for Tier column, if needed for others then we can add here
		           $(column.header()).append("<br>")
		           var select = $('<select><option value=""></option></select>')
		                               .appendTo($(column.header()))
		                               .on('change', function () {
		                 var val = $.fn.dataTable.util.escapeRegex(
		                     $(this).val()
		                 );
		 
		                 column
		                     .search(val ? '^' + val + '$' : '', true, false)
		                     .draw();
		             });
		           column.data().unique().sort().each(function (d, j) {
		             select.append('<option value="' + d + '">' + d + '</option>')
		          } );
		       }   //end of if
		 
		    } );
		},
    	order:[],        
    	ajax:{
    		url:'/admin/getEnvProperty',
    		dataSrc:'envpropertyrecord',
			type:'GET',
			dataType:'json' 
		    },
        paging:false,
        orderable:false,
        language : {
			url : "/getDatatableLanguage"
		},
        columnDefs: [
        	{
				targets : 0,
				data : 'id',
				title: 'Id'
			},
			{
				targets : 1,
				data : "tier",
				title: "Tier",
				orderable: false
			},
			{
				targets : 2,
				data : "name",
				title: "Name"
			},
			{
				targets : 3,
				data : "value",
				title: "Value",

			},
            {
                targets:4,
				data: "text", 
				className: "text-center",
                orderable: false,
                title:"Action",
                render: function (data, type, row, meta) {
                	//console.log(row);
                	var createDt;
                	var updateDt;
                	var comments=row.comments;
                	if(comments!=null){
                		comments= comments.replace(/"/g, "'");
                		}
                	if(row.createDt!=null){
                		 createDt= moment(row.createDt).format('MM-DD-YYYY')
                	}
                	else{
                		createDt='';
                	}
                	if(row.updateDt!=null){
                		 updateDt=moment(row.updateDt).format('MM-DD-YYYY')
                	}else{updateDt='';}
	        		return '<i class="fa fa-info-circle" title="' + comments + '" data-toggle="tooltip"/> &nbsp&nbsp' + '<i class="far fa-edit click-edit"title="Edit" style="cursor:pointer" data-toggle="modal" data-target="#edit_envProperty_modal" data-id="' +
	        			row.id  + '" data-tier="' + row.tier + '" data-name="' + row.name + '" data-value="' + row.value + '" data-comments="' + comments +
	        			'" data-createDt="' + createDt + '" data-createUserName="' + row.createUserName + '" data-updateDt="' + updateDt + '" data-updateUserName="' + row.updateUserName + '"/>';
	        		}
            }
            
        ]
    
        
    } );
	} 


function editEnvPropertyRecord(){
	$("#edit_envProperty_modal").on('show.bs.modal', function (e) {
		document.getElementById('editEnvPropertyErrorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('errorMessageDiv').style.display = 'none';
	    var target = jq(e.relatedTarget);
	    //console.log("target: "+target);
	    var id = target.data("id");
	    var tier=target.data("tier");
	    var name=target.data("name");
	    var value=target.data("value");
	    var comments=target.data("comments");
	    var createDt=target.data("createdt");
	    var createUserName=target.data("createusername");
	    var updateDt=target.data("updatedt");
	    var updateUserName=target.data("updateusername");
	    
        $(this).find('.modal-body #idForm').val(id);
        $(this).find('.modal-body #tierForm').val(tier).attr('selected', 'selected');
        $(this).find('.modal-body #nameForm').val(name);
        $(this).find('.modal-body #valueForm').val(value);
        $(this).find('.modal-body #commentsForm').val(comments);
        $(this).find('.modal-body #createDtForm').val(createDt);
        $(this).find('.modal-body #createUserNameForm').val(createUserName);
        $(this).find('.modal-body #updateDtForm').val(updateDt);
        $(this).find('.modal-body #updateUserNameForm').val(updateUserName);
       
	});
	
	jq('#update_form').on("submit", function(event) {
		event.preventDefault();
		var edit_modal = jq('#edit_envProperty_modal');
	    var id = edit_modal.find('#idForm').val();
	    var tier = edit_modal.find('#tierForm').val();
	    var name = edit_modal.find('#nameForm').val();
	    var value = edit_modal.find('#valueForm').val();
	    var comments = edit_modal.find('#commentsForm').val();
	    if(name == ''){
	    	document.getElementById('editEnvPropertyErrorMessage').innerHTML = 'Please enter Name!!';
			document.getElementById('editEnvPropertyErrorMessageDiv').style.display = '';
			return false;
		}
		if(value == ''){
			document.getElementById('editEnvPropertyErrorMessage').innerHTML = 'Please enter Value!!';
			document.getElementById('editEnvPropertyErrorMessageDiv').style.display = '';
			return false;
		}
		else{
			$.ajax({
				url : '/admin/updateEnvProperty',
				type: "POST",
				data : {
					id: id,
					name:name,
					value:value,
					tier:tier,
					comments:comments
					},
				dataType: "html",
				success: function(data, textStatus, jqXHR)
				{
					$('#update').val("Save");

                    // hide the Bootstrap modal
                    $('#edit_envProperty_modal').modal('hide');
					var obj = JSON.parse(data);
					if(obj.message != null && obj.message != ""){
						document.getElementById('successMessage').innerHTML = obj.message;
						document.getElementById('successMessageDiv').style.display = '';
					}
					else{
						document.getElementById('errorMessage').innerHTML = obj.errormessage;
						document.getElementById('errorMessageDiv').style.display = '';
					}
					//getEnvPropertyData(); //Commented  as apart of CR QC48867
					envTable.ajax.reload( null, false ); //Added as apart of CR QC48867
					return false;
				}
			});}
	   
	});

}


function addEnvPropertyRecord(){
	
	document.getElementById('successMessageDiv').style.display = 'none';
	document.getElementById('errorMessageDiv').style.display = 'none';
	//console.log(categoryId);
	var name = $('#name').val().trim();
	var value = $('#value').val().trim();
	var comments = $('#comments').val().trim();
	var envTier = document.getElementById("tier");
	var tier = envTier.options[envTier.selectedIndex].text;
	
	
	if(name == ''){
		document.getElementById('errorMessage').innerHTML = "Please enter Name!!"
		document.getElementById('errorMessageDiv').style.display = '';
		return false;
	}
	if(value == ''){
		document.getElementById('errorMessage').innerHTML = "Please enter Value!!"
			document.getElementById('errorMessageDiv').style.display = '';
		return false;
	}
	else{
		$.ajax({
			url : '/admin/insertEnvProperty',
			type: "POST",
			data : {
				name:name,
				value:value,
				tier:tier,
				comments:comments
				},
			dataType: "html",
			success: function(data, textStatus, jqXHR)
			{
				var obj = JSON.parse(data);
//				console.log(obj);
				if(obj.message != null && obj.message != ""){
					document.getElementById('successMessage').innerHTML = obj.message;
					document.getElementById('successMessageDiv').style.display = '';
				}
				else{
					document.getElementById('errorMessage').innerHTML = obj.errormessage;
					document.getElementById('errorMessageDiv').style.display = '';
				}
				//getEnvPropertyData(); //Commented  as apart of CR QC48867
				envTable.ajax.reload( null, false ); //Added as apart of CR QC48867
				return false;
			}
		});
	}
}

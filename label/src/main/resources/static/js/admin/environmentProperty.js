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
				title: "Tier"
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
				render: function (data, type, full, meta) {
                    return "<div style='width:150px;word-break: break-word;'>" + data + "</div>";
                }

			},
			{
				targets : 4,
				data : "createDt",
				orderable : false,
				title : "Created On",
				render : function ( data, type, row, meta ) {
					if(data!=null)
						return (moment(data).format('MM-DD-YYYY'));
					else
						return '';
				}
			},
			{
				targets : 5,
				data : "createUserName",
				orderable : false,
				title : "Created By"
			},
			{
				targets : 6,
				data : "updateDt",
				orderable : false,
				title : "Updated On",
				render : function ( data, type, row, meta ) {
					if(data!=null)
						return (moment(data).format('MM-DD-YYYY'));
					else
						return '';
				}
			},
			{
				targets : 7,
				data : "updateUserName",
				orderable : false,
				title : "Updated By"
			},
			{
				targets : 8,
				data : "text",
				orderable : false,
				title : "Comments",
				render: function (data, type, row, meta) {
//					return '<i class="fa fa-info-circle" data-toggle="tooltip">';
					var comment=row.comments;
					comment= comment.replace(/"/g, "'");
					return '<i class="fa fa-info-circle" title="' + comment + '" data-toggle="tooltip"/>';
				}
			
			},
            {
                targets:9,
				data: "text", 
				className: "text-center",
                orderable: false,
                title:"Edit",
                render: function (data, type, row, meta) {
//                	console.log(row);
                	var comments=row.comments;
					comments= comments.replace(/"/g, "'");
	        		return '<i class="far fa-edit click-edit" data-toggle="modal" data-target="#edit_envProperty_modal" data-id="' +
	        			row.id  + '" data-tier="' + row.tier + '" data-name="' + row.name + '" data-value="' + row.value + '" data-comments="' + comments + '"/>';
	        		}
            }
            
        ]
    
        
    } );
	} 


function editEnvPropertyRecord(){
	$("#edit_envProperty_modal").on('show.bs.modal', function (e) {
		document.getElementById('editEnvPropertyErrorMessageDiv').style.display = 'none';
	    var target = jq(e.relatedTarget);
	    //console.log("target: "+target);
	    var id = target.data("id");
	    var tier=target.data("tier");
	    var name=target.data("name");
	    var value=target.data("value");
	    var comments=target.data("comments");
	    
        $(this).find('.modal-body #id').val(id);
        $(this).find('.modal-body #tier').val(tier).attr('selected', 'selected');
        $(this).find('.modal-body #name').val(name);
        $(this).find('.modal-body #value').val(value);
        $(this).find('.modal-body #comments').val(comments);
       
	});
	
	jq('#update_form').on("submit", function(event) {
		event.preventDefault();
		var edit_modal = jq('#edit_envProperty_modal');
	    var id = edit_modal.find('#id').val();
	    var tier = edit_modal.find('#tier').val();
	    var name = edit_modal.find('#name').val();
	    var value = edit_modal.find('#value').val();
	    var comments = edit_modal.find('#comments').val();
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
					getEnvPropertyData();
					return false;
				},
				error: function (jqXHR, textStatus, errorThrown)
				{	
					$('#edit_envProperty_modal').modal('hide');
					document.getElementById('errorMessage').innerHTML =errorThrown;
					document.getElementById('errorMessageDiv').style.display = '';
					return false;
				}
			});}
	   
	});

}


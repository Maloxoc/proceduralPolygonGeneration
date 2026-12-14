extends Node

const MAX_PORT := 65535

const BASE_URL := "http://localhost:8080"
const METHOD := "http"
var host := "localhost"
var port := 8080

func get_url_string() -> String:
	return "{0}://{1}:{2}".format([METHOD, host, port])

func _init() -> void:
	var args: Array = Array(OS.get_cmdline_args())
	var parsed := _parse_inputs(args)
	_handle_inputs(parsed)

func _parse_inputs(args: Array) -> Dictionary[String, String]:
	var arguments: Dictionary[String, String] = {}
	for argument in args:
		if argument.find("=") > -1:
			var key_value = argument.split("=")
			arguments[key_value[0].lstrip("--")] = key_value[1]
	
	return arguments

func _handle_inputs(arguments: Dictionary[String, String]) -> void:
	if (arguments.has("host")):
		_parse_host(arguments["host"])
	if (arguments.has("port")):
		_parse_port(arguments["port"])

func _parse_host(arg: String):
	host = arg

func _parse_port(arg: String):
	if not _validate_port(arg):
		var message: String = "The given port ({0}) is not a valid port. Using default port ({1}).".format([arg, port])
		print(message)
		return
	
	port = int(arg)

func _validate_port(arg: String):
	if not arg.is_valid_int():
		return false
	
	var port_arg := int(arg)
	if port_arg > MAX_PORT:
		return false
	
	# deliberately separated from last check
	return true

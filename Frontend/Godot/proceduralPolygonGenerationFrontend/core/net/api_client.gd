extends Node

var base_url := GlobalConsts.BASE_URL

func fire_and_forget(api: APIConfig.endpoint):
	fire_and_forget_with(api, "")

func fire_and_forget_with(api: APIConfig.endpoint, data):
	request_with_typed(api, data, APIConfig.parse_options.RAW, func (_x): pass)

func request(api: APIConfig.endpoint, callback: Callable):
	request_typed(api, APIConfig.parse_options.JSON, callback)

func request_typed(api: APIConfig.endpoint, return_type: APIConfig.parse_options, callback: Callable):
	request_with_typed(api, "", return_type, callback)

func request_with(api: APIConfig.endpoint, data, callback: Callable, ...endpoint_data):
	var args: Array = [api, data, APIConfig.parse_options.JSON, callback]
	args.append_array(endpoint_data)
	self.request_with_typed.callv(args)

func request_with_typed(api: APIConfig.endpoint, data, return_type: APIConfig.parse_options, callback: Callable, ...endpoint_data):
	var args: Array[Variant] = [api]
	args.append_array(endpoint_data)
	
	var config: Dictionary = APIConfig.get_config_for.callv(args)
	var endpoint: String = config["endpoint"]
	var header: Array[String] = config["header"]
	var method: HTTPClient.Method = config["method"]
	
	if GlobalConsts.DEBUG:
		print(config)
	
	var url := base_url + "/{0}".format([endpoint])
	var response_data = await _start_request(url, header, method, data, return_type)

	if response_data["err"] == ERR_PARSE_ERROR:
		push_error("Error while requesting resource '{0}' with method '{1}' and data '{2}'. Used headers:{3}".format([url, method, data, str(header)]))
	else:
		callback.call(response_data["result"])
	
## Starts a specified HTTP Request asynchronously. Informs the callback when the response has arrived
func _start_request(url: String, header: Array[String], method: HTTPClient.Method, data, return_type: APIConfig.parse_options):
	var response_data := {}
	
	if data is DTO:
		data = data.to_json()
	
	var http_request := HTTPRequest.new()
	add_child(http_request)
	http_request.request(url, header, method, data)
	var response = await http_request.request_completed
	remove_child(http_request)
	http_request.queue_free()
	
	response_data = _parse_response(response[0], response[1], response[2], response[3], return_type)
	return response_data

## parses a generic HTTPRequest response
static func _parse_response(result: int, response_code: int, headers: PackedStringArray, body: PackedByteArray, return_type: APIConfig.parse_options) -> Dictionary:
	if result == OK && response_code == 200:
		match return_type:
			APIConfig.parse_options.RAW: return {"err": OK, "result": body}
			APIConfig.parse_options.JSON: return _parse_json(body)
	
	var error_message := "Something went wrong when parsing the response: result: {0}; response code: {1}; headers:\n".format([result, response_code])
	for h: String in headers:
		error_message += h + "\n"
	
	error_message += "\nRaw Body:\n {0}".format([body])
	push_error(error_message)
	return {"err": ERR_PARSE_ERROR, "result": null}

static func _parse_json(body: PackedByteArray) -> Dictionary:
	var json := JSON.new()
	var err := json.parse(body.get_string_from_utf8())
	
	if err == OK:
		return {"err": OK, "result": json.data}
	else:
		var error_message := "Something went wrong when parsing json data: json code: {0}\n".format([err])
		
		error_message += "\nBody:\n {0}".format([body.get_string_from_utf8()])
		push_error(error_message)
		return {"err": ERR_PARSE_ERROR, "result": null}

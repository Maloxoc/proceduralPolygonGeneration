class_name APIConfig

enum endpoint {
	ADD_EDGES,
	GET_EDGES,
	DELETE_EDGES,
	GENERATE_MESH,
	REQUEST_GENERATOR,
	GET_LATEST_MESH,
	GET_MESH,
	GET_POSSIBLE_DESCRIPTORS,
	GET_SAMPLES,
	ADD_SAMPLE,
	DELETE_SAMPLE,
	GET_IMAGE_PRESETS,
	GENERATE_NEW_IMAGE
}

enum parse_options {RAW, JSON}

const APPLICATION_JSON: Array[String] = ["Content-Type: application/json"]
const PLAIN_TEXT: Array[String] = ["Content-Type: text/plain"]

## Single source of truth: URL path, headers, and HTTP method per [enum endpoint]. 
## To add a new endpoint, add one enum value here and one entry below — nothing else needs to change.
static var _configs: Dictionary [endpoint, Dictionary]= {
	endpoint.ADD_EDGES: _create_config("edges", APPLICATION_JSON, HTTPClient.Method.METHOD_POST),
	endpoint.GET_EDGES: _create_config("edges", APPLICATION_JSON, HTTPClient.Method.METHOD_GET),
	endpoint.DELETE_EDGES: _create_config("edges", [], HTTPClient.Method.METHOD_DELETE),
	endpoint.GENERATE_MESH: _create_config("geometry/mesh", APPLICATION_JSON, HTTPClient.Method.METHOD_POST),
	endpoint.REQUEST_GENERATOR: _create_config("geometry/request/generator", APPLICATION_JSON, HTTPClient.Method.METHOD_POST),
	endpoint.GET_LATEST_MESH: _create_config("cache/mesh", PLAIN_TEXT, HTTPClient.Method.METHOD_GET),
	endpoint.GET_MESH: _create_config("cache/mesh/{0}", PLAIN_TEXT, HTTPClient.Method.METHOD_GET),
	endpoint.GET_POSSIBLE_DESCRIPTORS: _create_config("cache/mesh/descriptors/next", APPLICATION_JSON, HTTPClient.Method.METHOD_GET),
	endpoint.GET_SAMPLES: _create_config("samples", APPLICATION_JSON, HTTPClient.Method.METHOD_GET),
	endpoint.ADD_SAMPLE: _create_config("samples/add", APPLICATION_JSON, HTTPClient.Method.METHOD_POST),
	endpoint.DELETE_SAMPLE: _create_config("samples/delete", PLAIN_TEXT, HTTPClient.Method.METHOD_DELETE),
	endpoint.GET_IMAGE_PRESETS: _create_config("samples/presets", [], HTTPClient.Method.METHOD_GET),
	endpoint.GENERATE_NEW_IMAGE: _create_config("wfc/generate/fromSample", APPLICATION_JSON, HTTPClient.Method.METHOD_POST)
}

static func get_config_for(api: APIConfig.endpoint, ...endpoint_data) -> Dictionary[String, Variant]:
	var out: Dictionary = _configs[api].duplicate(true)
	out["endpoint"] = out["endpoint"].format(endpoint_data)
	return out
		
		
	

static func _create_config(api: String, headers: Array[String], method: HTTPClient.Method) -> Dictionary[String, Variant]:
	return {
		"endpoint": api,
		"header": headers,
		"method": method
	}

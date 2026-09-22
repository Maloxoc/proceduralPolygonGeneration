class_name APIConfig

enum request {
	ADD_EDGES,
	GET_EDGES,
	DELETE_EDGES,
	GENERATE_MESH,
	GET_LATEST_MESH,
	GET_MESH,
	GET_POSSIBLE_DESCRIPTORS,
	GET_SAMPLES,
	ADD_SAMPLE,
	DELETE_SAMPLE,
	GET_IMAGE_PRESETS,
	GENERATE_NEW_IMAGE
}

const APPLICATION_JSON: Array[String] = ["Content-Type: application/json"]
const PLAIN_TEXT: Array[String] = ["Content-Type: text/plain"]

static var ADD_EDGES_CONFIG := _create_config("edges", APPLICATION_JSON, HTTPClient.Method.METHOD_POST)
static var GET_EDGES_CONFIG := _create_config("edges", APPLICATION_JSON, HTTPClient.Method.METHOD_GET)
static var DELETE_EDGES_CONFIG := _create_config("edges", [], HTTPClient.Method.METHOD_DELETE)
static var GENERATE_MESH_CONFIG := _create_config("geometry/mesh", APPLICATION_JSON, HTTPClient.Method.METHOD_POST)
static var GET_LATEST_MESH_CONFIG := _create_config("cache/mesh", PLAIN_TEXT, HTTPClient.Method.METHOD_GET)
static var GET_MESH_CONFIG := _create_config("cache/mesh/{0}", PLAIN_TEXT, HTTPClient.Method.METHOD_GET)
static var GET_POSSIBLE_DESCRIPTORS_CONFIG := _create_config("cache/mesh/descriptors/next", APPLICATION_JSON, HTTPClient.Method.METHOD_GET)
static var GET_SAMPLES_CONFIG := _create_config("samples", APPLICATION_JSON, HTTPClient.Method.METHOD_GET)
static var ADD_SAMPLE_CONFIG := _create_config("samples/add", APPLICATION_JSON, HTTPClient.Method.METHOD_POST)
static var DELETE_SAMPLE_CONFIG := _create_config("samples/delete", PLAIN_TEXT, HTTPClient.Method.METHOD_DELETE)
static var GET_IMAGE_PRESETS_CONFIG := _create_config("samples/presets", [], HTTPClient.Method.METHOD_GET)
static var GENERATE_NEW_IMAGE_CONFIG := _create_config("wfc/generate/fromSample", APPLICATION_JSON, HTTPClient.Method.METHOD_POST)

static func get_config_for(api: APIConfig.request, ...endpoint_data) -> Dictionary[String, Variant]:
	var out := {}
	match api:
		request.ADD_EDGES: out = ADD_EDGES_CONFIG
		request.GET_EDGES: out = GET_EDGES_CONFIG
		request.DELETE_EDGES: out = DELETE_EDGES_CONFIG
		request.GENERATE_MESH: out = GENERATE_MESH_CONFIG
		request.GET_LATEST_MESH: out = GET_LATEST_MESH_CONFIG
		request.GET_MESH: out = GET_MESH_CONFIG
		request.GET_POSSIBLE_DESCRIPTORS: out = GET_POSSIBLE_DESCRIPTORS_CONFIG
		request.GET_SAMPLES: out = GET_SAMPLES_CONFIG
		request.ADD_SAMPLE: out = ADD_SAMPLE_CONFIG
		request.DELETE_SAMPLE: out = DELETE_SAMPLE_CONFIG
		request.GET_IMAGE_PRESETS: out = GET_IMAGE_PRESETS_CONFIG
		request.GENERATE_NEW_IMAGE: out = GENERATE_NEW_IMAGE_CONFIG
	
	out = out.duplicate(true)
	out["endpoint"] = out["endpoint"].format(endpoint_data)
	
	return out
		
		
	

static func _create_config(api: String, headers: Array[String], method: HTTPClient.Method) -> Dictionary[String, Variant]:
	return {
		"endpoint": api,
		"header": headers,
		"method": method
	}

package cesur.dam.g1.ai;

import java.util.Map;

public class Solicitud {
    private String tool;
    private Map<String, String> parametros;

    public String getTool() {
        return tool;
    }

    public void setTool(String tool) {
        this.tool = tool;
    }

    public Map<String, String> getParametros() {
        return parametros;
    }

    public void setParametros(Map<String, String> parametros) {
        this.parametros = parametros;
    }
}

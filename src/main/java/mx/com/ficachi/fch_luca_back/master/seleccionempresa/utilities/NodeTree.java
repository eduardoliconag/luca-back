package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class NodeTree {

    static class Node {
        int id;
        Integer idPadre; // Nullable for root nodes
        String nombre;
        int nivel;
        List<Node> hijos = new ArrayList<>();

        public Node(int id, Integer idPadre, String nombre, int nivel) {
            this.id = id;
            this.idPadre = idPadre;
            this.nombre = nombre;
            this.nivel = nivel;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("id", id);
            map.put("nombre", nombre);
            map.put("nivel", nivel);
            map.put("hijos", hijos.stream().map(Node::toMap).collect(Collectors.toList()));
            return map;
        }
    }

    public static List<Map<String, Object>> buildTree(List<Map<String, Object>> nodesBD) {
        Map<Integer, Node> nodeMap = new HashMap<>();
        List<Node> rootNodes = new ArrayList<>();
        List<Node> nodes = convertirBDNodesANodes(nodesBD);

        // Create a map of id -> node
        for (Node node : nodes) {
            nodeMap.put(node.id, node);
        }

        // Build tree
        for (Node node : nodes) {
            if (node.idPadre == null || node.idPadre.equals(0)) {
                rootNodes.add(node); // Root node
            } else {
                Node parent = nodeMap.get(node.idPadre);
                if (parent != null) {
                    parent.hijos.add(node); // Add as child to parent
                }
            }
        }

        // Convert root nodes to a list of maps
        return rootNodes.stream().map(Node::toMap).collect(Collectors.toList());
    }

    private static List<Node> convertirBDNodesANodes(List<Map<String, Object>> bDNodes) {
        List<Node> listaResultante = new ArrayList<>();
        bDNodes.forEach(original -> {
            Node nuevo = new Node(
                    (int) original.get("id_centro_de_costo"),
                    (Integer) original.get("categoria_superior"),
                    (String) original.get("nombre"),
                    (int) original.get("nivel")
            );
            listaResultante.add(nuevo);
        });
        return listaResultante;
    }
}
package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CADENA_CLASEDEUTILERIA;

public class NodeTree {

    public static final String ID = "id";
    public static final String NOMBRE = "nombre";
    public static final String SUPERIOR = "superior";
    public static final String HIJOS = "hijos";
    public static final String NIVEL = "nivel";
    public static final String EN_USO = "en_uso";

    private NodeTree() {
        throw new IllegalStateException(CADENA_CLASEDEUTILERIA);
    }

    /**
     * Objeto con el formato necesario para ordenar los resultados de una lista en formato de un arbol.
     */
    static class Node {
        /**
         * Identificador del objeto en la BD.
         */
        int id;
        /**
         * Identificador del padre u objeto superior del objeto actual (Puede almacenar 0 o 1 para indicar que no tiene).
         */
        Integer idPadre;
        /**
         * Nombre que posee el objeto en la BD.
         */
        String nombre;
        /**
         * Nivel en el que se encuentra el objeto en la BD.
         */
        int nivel;
        Long enUso;
        /**
         * Lista que almacena los hijos o nodos que tengan como superior o padre al objeto actual.
         */
        List<Node> hijos = new ArrayList<>();

        /**
         * Constructor de un nodo de un arbol.
         * @param id Identificador del objeto en la BD.
         * @param idPadre Identificador del padre u objeto superior del objeto actual (Puede almacenar 0 o 1 para
         *                indicar que no tiene).
         * @param nombre Nombre que posee el objeto en la BD.
         * @param nivel Nivel en el que se encuentra el objeto en la BD.
         */
        public Node(int id, Integer idPadre, String nombre, int nivel, Long enUso) {
            this.id = id;
            this.idPadre = idPadre;
            this.nombre = nombre;
            this.nivel = nivel;
            this.enUso = enUso;
        }

        /**
         * Se encarga de convertir los nodos a un formato mapeado de identificador con contenido.
         */
        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put(ID, id);
            map.put(NOMBRE, nombre);
            map.put(NIVEL, nivel);
            map.put(EN_USO, enUso);
            map.put(HIJOS, hijos.stream().map(Node::toMap).toList());
            return map;
        }
    }

    /**
     * Encargado de dar formato a la lista que recibe para convertirla en un arbol.
     * @param nodesBD Lista extraida de la BD de los objetos que adoptaran el formato de un nodo para dar como resultado
     *                 un arbol.
     * @return Lista de objetos mapeados en formato de arbol.
     */
    public static List<Map<String, Object>> buildTree(List<Map<String, Object>> nodesBD, Integer ident) {
        Map<Integer, Node> nodeMap = new HashMap<>();
        List<Node> rootNodes = new ArrayList<>();
        List<Node> nodes = convertirBDNodesANodes(nodesBD);

        // Create a map of id -> node
        for (Node node : nodes) {
            nodeMap.put(node.id, node);
        }

        darFormato(ident, nodes, rootNodes, nodeMap);

        // Convert root nodes to a list of maps
        return rootNodes.stream().map(Node::toMap).toList();
    }

    /**
     * Arma el arbol.
     * @param ident Identificador del nodo a eliminar.
     * @param nodes Lista completa de los nodos.
     * @param rootNodes Lista de los padres.
     * @param nodeMap Lista completa de los nodos mapeados.
     */
    private static void darFormato(Integer ident, List<Node> nodes, List<Node> rootNodes, Map<Integer, Node> nodeMap) {
        for (Node node : nodes) {
            if ((ident == null && (node.idPadre == null || node.idPadre.equals(0))) || (ident != null && node.id == ident)) {
                rootNodes.add(node); // Root node
            } else {
                Node parent = nodeMap.get(node.idPadre);
                if (parent != null) {
                    parent.hijos.add(node); // Add as child to parent
                }
            }
        }
    }

    /**
     * Encargado de convertir los objetos de la BD a nodos.
     * @param bDNodes Lista de objetos mapeados extraidos de la BD.
     * @return Lista de nodos.
     */
    private static List<Node> convertirBDNodesANodes(List<Map<String, Object>> bDNodes) {
        List<Node> listaResultante = new ArrayList<>();
        bDNodes.forEach(original -> {
            Node nuevo = new Node(
                    (int) original.get(ID),
                    (Integer) original.get(SUPERIOR),
                    (String) original.get(NOMBRE),
                    (int) original.get(NIVEL),
                    (Long) original.get(EN_USO)
            );
            listaResultante.add(nuevo);
        });
        return listaResultante;
    }
}
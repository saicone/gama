/*
 * MIT License.
 *
 * Copyright (c) 2023-2026 Rubenicos
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.saicone.gama.io;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * An XML parser that resolve node variables.<br>
 * This parser is made specifically to work with maven repository metadata.
 *
 * @author Rubenicos
 */
public class XmlParser {

    private static final Pattern NODE_VARIABLE = Pattern.compile("\\$\\{([^}]+)}");

    private final Supplier<DocumentBuilder> docBuilder;
    private final Supplier<Transformer> transformer;

    /**
     * Constructs an XML parser with default parameters.
     */
    public XmlParser() {
        final ThreadLocal<DocumentBuilder> docBuilder = ThreadLocal.withInitial(XmlParser::defaultBuilder);
        final ThreadLocal<Transformer> transformer = ThreadLocal.withInitial(XmlParser::defaultTransformer);
        this.docBuilder = docBuilder::get;
        this.transformer = transformer::get;
    }

    /**
     * Constructs an XML parser with provided parameters.
     *
     * @param docBuilder  the document builder to use
     * @param transformer the element transformer to use
     */
    public XmlParser(@NotNull DocumentBuilder docBuilder, @NotNull Transformer transformer) {
        this(() -> docBuilder, () -> transformer);
    }

    /**
     * Constructs an XML parser with provided parameters.
     *
     * @param docBuilder  the document builder supplier to use
     * @param transformer the element transformer supplier to use
     */
    public XmlParser(@NotNull Supplier<DocumentBuilder> docBuilder, @NotNull Supplier<Transformer> transformer) {
        this.docBuilder = docBuilder;
        this.transformer = transformer;
    }

    @NotNull
    private static DocumentBuilder defaultBuilder() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://xml.org/sax/features/validation", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-dtd-grammar", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            return factory.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            throw new RuntimeException("Cannot initialize document builder", e);
        }
    }

    @NotNull
    private static Transformer defaultTransformer() {
        try {
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "no");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            return transformer;
        } catch (TransformerConfigurationException e) {
            throw new RuntimeException("Cannot initialize transformer", e);
        }
    }

    /**
     * Read and parse XML string as {@link Document}.
     *
     * @param xml the XML string to parse
     * @return    a newly generated document
     * @throws IOException if any IO errors occur
     * @throws SAXException if any parse errors occur
     */
    @NotNull
    public Document parse(@NotNull String xml) throws IOException, SAXException {
        return parse(new StringReader(xml));
    }

    /**
     * Read and parse {@link InputStream} as {@link Document}.
     *
     * @param input the input stream to parse
     * @return      a newly generated document
     * @throws IOException if any IO errors occur
     * @throws SAXException if any parse errors occur
     */
    @NotNull
    public Document parse(@NotNull InputStream input) throws IOException, SAXException {
        return getDocBuilder().parse(input);
    }

    /**
     * Read and parse {@link File} as {@link Document}.
     *
     * @param file the file to parse
     * @return     a newly generated document
     * @throws IOException if any IO errors occur
     * @throws SAXException if any parse errors occur
     */
    @NotNull
    public Document parse(@NotNull File file) throws IOException, SAXException {
        return getDocBuilder().parse(file);
    }

    /**
     * Read and parse {@link Reader} as {@link Document}.
     *
     * @param reader the reader to parse
     * @return       a newly generated document
     * @throws IOException if any IO errors occur
     * @throws SAXException if any parse errors occur
     */
    @NotNull
    public Document parse(@NotNull Reader reader) throws IOException, SAXException {
        return getDocBuilder().parse(new InputSource(reader));
    }

    /**
     * Get document builder used to parse documents.
     *
     * @return a document builder
     */
    @NotNull
    public DocumentBuilder getDocBuilder() {
        final DocumentBuilder docBuilder = this.docBuilder.get();
        docBuilder.reset();
        return docBuilder;
    }

    /**
     * Get transformed used on this instance.
     *
     * @return a transformer
     */
    @NotNull
    public Transformer getTransformer() {
        final Transformer transformer = this.transformer.get();
        transformer.reset();
        return transformer;
    }

    /**
     * Get node from element at provided path.
     *
     * @param element the element to see
     * @param path    the key path
     * @return        a node from provided path or null
     */
    @Nullable
    public Node getNode(@NotNull Element element, @NotNull String... path) {
        Element node = element;
        for (int i = 0; i < path.length; i++) {
            String key = path[i];
            // Try to get from child nodes
            NodeList list = node.getChildNodes();
            boolean found = false;
            for (int i1 = 0; i1 < list.getLength(); i1++) {
                Node n = list.item(i1);
                // Compare name with key
                if (n.getNodeName().equals(key)) {
                    if (n instanceof Element) {
                        node = (Element) n;
                        found = true;
                        break;
                    }
                    if (i + 1 >= path.length) {
                        return n;
                    } else {
                        return null;
                    }
                }
            }
            if (found) {
                continue;
            }
            // Try to get from node list
            list = node.getElementsByTagName(key);
            if (list.getLength() > 0) {
                Node n;
                if (i + 1 < path.length) {
                    // Try to find index from next key
                    String nextKey = path[i + 1];
                    if (nextKey.equals("-1")) {
                        // Latest index
                        n = list.item(list.getLength() - 1);
                        i++;
                    } else {
                        try {
                            // Index number
                            n = list.item(Integer.parseInt(nextKey));
                            i++;
                        } catch (NumberFormatException e) {
                            n = list.item(0);
                        }
                    }
                } else {
                    n = list.item(0);
                }
                if (n instanceof Element) {
                    node = (Element) n;
                    continue;
                }
                if (i + 1 >= path.length) {
                    return n;
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }
        return node;
    }

    /**
     * Get element inside element at provided path.
     *
     * @param element the element to see
     * @param path    the key path
     * @return        a element from provided path or null
     */
    @Nullable
    public Element getElement(@NotNull Element element, @NotNull String... path) {
        final Node node = getNode(element, path);
        return node instanceof Element ? (Element) node : null;
    }

    /**
     * Get element list from provided element path by tag name.
     *
     * @param element the element to see
     * @param tag     the tag name to match elements
     * @param path    the key path
     * @return        a list containing all the found nodes
     */
    @NotNull
    public List<Element> getElements(@NotNull Element element, @NotNull String tag, @NotNull String... path) {
        final List<Element> elements = new ArrayList<>();
        Node node = getElement(element, path);
        if (node == null) {
            return elements;
        }
        NodeList list = ((Element) node).getElementsByTagName(tag);
        for (int i = 0; i < list.getLength(); i++) {
            node = list.item(i);
            if (node instanceof Element) {
                elements.add((Element) node);
            }
        }
        return elements;
    }

    /**
     * Get text content from element path.
     *
     * @param document the full document if the text content have any node variable to parse
     * @param element  the element to see
     * @param path     the key path
     * @return         a parsed string representing the found text from node at path or null
     */
    @Nullable
    public String getTextContent(@NotNull Element document, @NotNull Element element, @NotNull String... path) {
        return getTextContentOrDefault(document, element, null, path);
    }

    /**
     * Get text content from element path or use default value if node don't exist.
     *
     * @param document the full document if the text content have any node variable to parse
     * @param element  the element to see
     * @param def      the default text
     * @param path     the key path
     * @return         a parsed string representing the found text from node at path or null
     */
    @Nullable
    public String getTextContentOrDefault(@NotNull Element document, @NotNull Element element, @Nullable String def, @NotNull String... path) {
        Node node = getNode(element, path);
        if (node == null) {
            return def;
        }
        String s = node.getTextContent();
        if (s == null) {
            return null;
        }
        while (true) {
            final Matcher matcher = NODE_VARIABLE.matcher(s);
            if (!matcher.find()) {
                break;
            }
            String match = matcher.group(1);
            if (!match.startsWith("project.") && !match.startsWith("pom.")) {
                // Try to find at properties path
                final String result = getTextContent(document, document, "properties", match);
                if (result != null) {
                    s = matcher.replaceFirst(result);
                    continue;
                }
            } else {
                // Remove unused prefix
                match = match.substring(match.indexOf('.') + 1);
            }
            // Find at path
            s = matcher.replaceFirst(String.valueOf(getTextContent(document, document, match.split("\\."))));
        }
        return s;
    }

    /**
     * Convert into {@link String} the provided {@link Element}.
     *
     * @param element the element to convert
     * @return        a newly generated string
     * @throws IOException if any IO errors occur
     * @throws TransformerException if an unrecoverable error occurs during the course of the transformation
     */
    @NotNull
    public String toString(@NotNull Element element) throws IOException, TransformerException {
        try (Writer writer = new StringWriter()) {
            getTransformer().transform(new DOMSource(element), new StreamResult(writer));
            return writer.toString();
        }
    }
}

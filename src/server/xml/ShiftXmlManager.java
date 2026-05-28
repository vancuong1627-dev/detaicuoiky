package server.xml;

import common.model.Shift;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ShiftXmlManager {

    private final String filePath;

    public ShiftXmlManager(String filePath) {
        this.filePath = filePath;
        File f = new File(filePath);
        if (!f.exists()) {
            createDefaultFile(f);
        }
    }

    private void createDefaultFile(File f) {
        try {
            f.getParentFile().mkdirs();
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();
            Element root = doc.createElement("shifts");
            doc.appendChild(root);
            saveDocument(doc, f);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public synchronized List<Shift> loadShifts() {
        List<Shift> shifts = new ArrayList<>();
        try {
            File f = new File(filePath);
            if (!f.exists()) return shifts;

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(f);
            doc.getDocumentElement().normalize();

            NodeList nodeList = doc.getElementsByTagName("shift");
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element elem = (Element) nodeList.item(i);
                Shift s = new Shift();
                s.setUserId(Integer.parseInt(getTagValue("userId", elem)));
                s.setUserName(getTagValue("userName", elem));
                s.setDate(getTagValue("date", elem));
                s.setShiftType(getTagValue("shiftType", elem));
                s.setStartTime(getTagValue("startTime", elem));
                s.setEndTime(getTagValue("endTime", elem));
                shifts.add(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return shifts;
    }

    public synchronized boolean addShift(Shift shift) {
        try {
            File f = new File(filePath);
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = f.exists() ? builder.parse(f) : builder.newDocument();

            Element root = doc.getDocumentElement();
            if (root == null) {
                root = doc.createElement("shifts");
                doc.appendChild(root);
            }

            Element shiftElem = doc.createElement("shift");
            appendElement(doc, shiftElem, "userId", String.valueOf(shift.getUserId()));
            appendElement(doc, shiftElem, "userName", shift.getUserName());
            appendElement(doc, shiftElem, "date", shift.getDate());
            appendElement(doc, shiftElem, "shiftType", shift.getShiftType());
            appendElement(doc, shiftElem, "startTime", shift.getStartTime());
            appendElement(doc, shiftElem, "endTime", shift.getEndTime());
            root.appendChild(shiftElem);

            saveDocument(doc, f);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public synchronized boolean deleteShift(int userId, String date, String shiftType) {
        try {
            File f = new File(filePath);
            if (!f.exists()) return false;

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(f);
            Element root = doc.getDocumentElement();

            NodeList nodeList = doc.getElementsByTagName("shift");
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element elem = (Element) nodeList.item(i);
                int uid = Integer.parseInt(getTagValue("userId", elem));
                String d = getTagValue("date", elem);
                String st = getTagValue("shiftType", elem);
                if (uid == userId && d.equals(date) && st.equals(shiftType)) {
                    root.removeChild(elem);
                    saveDocument(doc, f);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Shift> getShiftsByDate(String date) {
        List<Shift> result = new ArrayList<>();
        for (Shift s : loadShifts()) {
            if (s.getDate().equals(date)) result.add(s);
        }
        return result;
    }

    private void appendElement(Document doc, Element parent, String tagName, String value) {
        Element elem = doc.createElement(tagName);
        elem.setTextContent(value != null ? value : "");
        parent.appendChild(elem);
    }

    private String getTagValue(String tag, Element element) {
        NodeList nodeList = element.getElementsByTagName(tag);
        if (nodeList.getLength() > 0) {
            Node node = nodeList.item(0);
            if (node != null && node.getFirstChild() != null) {
                return node.getFirstChild().getNodeValue();
            }
        }
        return "";
    }

    private void saveDocument(Document doc, File file) throws TransformerException {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(file);
        transformer.transform(source, result);
    }
}

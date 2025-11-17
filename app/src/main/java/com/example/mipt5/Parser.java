package com.example.mipt5;

import android.util.Log;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.w3c.dom.Element;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Parser for ECB eurofxref-daily XML.
 * Example structure:
 * <Cube>
 *   <Cube time="2023-...">
 *     <Cube currency="USD" rate="1.2345"/>
 *     ...
 *   </Cube>
 * </Cube>
 */
public class Parser {
    private static final String TAG = "Parser";

    public static List<CurrencyRate> parseEcbXml(InputStream inputStream) {
        Log.d(TAG, "parseEcbXml() called");
        List<CurrencyRate> list = new ArrayList<>();
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(inputStream);
            doc.getDocumentElement().normalize();

            // Find all elements named "Cube" with attribute "currency"
            NodeList cubeList = doc.getElementsByTagName("Cube");
            for (int i = 0; i < cubeList.getLength(); i++) {
                if (cubeList.item(i) instanceof Element) {
                    Element el = (Element) cubeList.item(i);
                    if (el.hasAttribute("currency")) {
                        String code = el.getAttribute("currency");
                        String rateStr = el.getAttribute("rate");
                        double rate = Double.parseDouble(rateStr);
                        list.add(new CurrencyRate(code, rate));
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "parseEcbXml() error", e);
        }
        return list;
    }
}

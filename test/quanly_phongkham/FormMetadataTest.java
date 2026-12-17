package quanly_phongkham;

import java.awt.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/** So sánh metadata Matisse với các component/layout/model và event Java thực tế. */
public class FormMetadataTest {
    public static void main(String[] args) throws Exception {
        java.beans.Beans.setDesignTime(true);
        java.util.List<Path> forms;
        try(var files=Files.walk(Path.of("src","quanly_phongkham","view"))) {forms=files.filter(p->p.toString().endsWith(".form")).toList();}
        int count=0;
        try {
            for(Path form:forms) {
                var task=new java.util.concurrent.FutureTask<Integer>(()->check(form));
                SwingUtilities.invokeAndWait(task);count+=task.get();
            }
            System.out.println("PASS "+forms.size()+" form files, "+count+" metadata assertions");
        } finally {
            SwingUtilities.invokeAndWait(()->{for(Window window:Window.getWindows()) window.dispose();});
            java.beans.Beans.setDesignTime(false);
        }
    }
    private static int check(Path form) throws Exception {
        DocumentBuilderFactory factory=DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
        Document document=factory.newDocumentBuilder().parse(form.toFile());
        String className=form.toString().replace('\\','.').replace('/','.').replaceFirst("^src\\.","").replaceFirst("\\.form$","");
        Class<?> type=Class.forName(className);Object owner;
        try {owner=type.getConstructor().newInstance();}
        catch(NoSuchMethodException ex) {owner=type.getConstructor(Window.class).newInstance((Object)null);}
        int assertions=0;
        for(String tag:new String[]{"Component","Container"}) {
            NodeList nodes=document.getElementsByTagName(tag);
            for(int i=0;i<nodes.getLength();i++) {
                Element node=(Element)nodes.item(i);String name=node.getAttribute("name");
                Field field=type.getDeclaredField(name);field.setAccessible(true);Object component=field.get(owner);
                require(component!=null && Class.forName(node.getAttribute("class")).isInstance(component),form+" component "+name);assertions++;
                Element properties=child(node,"Properties");
                if(properties!=null) {
                    var descriptors=java.beans.Introspector.getBeanInfo(component.getClass()).getPropertyDescriptors();
                    Map<String,java.beans.PropertyDescriptor> available=new HashMap<>();
                    for(var descriptor:descriptors) available.put(descriptor.getName(),descriptor);
                    for(Element property:children(properties,"Property")) {
                        String propertyName=property.getAttribute("name");
                        require(available.containsKey(propertyName),form+" property "+name+"."+propertyName);assertions++;
                        if(propertyName.equals("model") && component instanceof JTable table) {
                            Element data=child(property,"Table");
                            if(data!=null) {
                                java.util.List<Element> columns=children(data,"Column");
                                require(table.getColumnCount()==columns.size(),form+" table column count");assertions++;
                                for(int column=0;column<columns.size();column++) {
                                    require(table.getColumnName(column).equals(columns.get(column).getAttribute("title")),form+" table heading "+column);assertions++;
                                    require(!table.getModel().isCellEditable(0,column),form+" readonly table "+name);assertions++;
                                }
                            }
                        }
                        if(propertyName.equals("model") && component instanceof JComboBox<?> combo) {
                            Element array=child(property,"StringArray");
                            if(array!=null) {
                                java.util.List<Element> items=children(array,"StringItem");
                                require(combo.getItemCount()==items.size(),form+" combo model "+name);assertions++;
                                for(int item=0;item<items.size();item++) {require(String.valueOf(combo.getItemAt(item)).equals(items.get(item).getAttribute("value")),form+" combo value "+item);assertions++;}
                            }
                        }
                    }
                }
                Element layout=child(node,"Layout");
                if(layout!=null && component instanceof Container container) {
                    String layoutName=layout.getAttribute("class");int start=layoutName.lastIndexOf("Design");
                    if(start>=0) {String expected="java.awt."+layoutName.substring(start+6);require(container.getLayout().getClass().getName().equals(expected),form+" layout "+name);assertions++;}
                }
            }
        }
        NodeList events=document.getElementsByTagName("EventHandler");
        for(int i=0;i<events.getLength();i++) {
            Element event=(Element)events.item(i);
            String parameters=event.getAttribute("parameters");Class<?>[] types;
            if(parameters.isBlank()) types=new Class<?>[0];
            else {String[] names=parameters.split(",");types=new Class<?>[names.length];for(int n=0;n<names.length;n++) types[n]=Class.forName(names[n].trim());}
            type.getDeclaredMethod(event.getAttribute("handler"),types);assertions++;
        }
        System.out.println("PASS "+form+" ("+assertions+")");return assertions;
    }
    private static Element child(Element parent,String name) {for(Node node=parent.getFirstChild();node!=null;node=node.getNextSibling()) if(node instanceof Element e && e.getTagName().equals(name)) return e;return null;}
    private static java.util.List<Element> children(Element parent,String name) {java.util.List<Element> result=new ArrayList<>();for(Node n=parent.getFirstChild();n!=null;n=n.getNextSibling()) if(n instanceof Element e && e.getTagName().equals(name)) result.add(e);return result;}
    private static void require(boolean condition,String label) {if(!condition) throw new AssertionError(label);}
}

package com.adobe.aem.guides.demo.core.servlets;

import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(service = Servlet.class)
@SlingServletResourceTypes(
        resourceTypes = "demo/components/page",
        methods = "GET",
        selectors = "devfolio",
        extensions = "json")
public class DevfolioResourceTypeServlet extends SlingSafeMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest req, SlingHttpServletResponse resp) throws IOException {
        Resource resource = req.getResource();          // the node the URL points to
        ValueMap props = resource.getValueMap();

        JsonObject json = new JsonObject();
        json.addProperty("type", "resource-type based");
        json.addProperty("path", resource.getPath());
        json.addProperty("title", props.get("jcr:title", "No title"));
        json.addProperty("template", props.get("cq:template", ""));
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(json.toString());
    }
}
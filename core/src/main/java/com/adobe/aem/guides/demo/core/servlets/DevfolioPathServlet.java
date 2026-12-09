
package com.adobe.aem.guides.demo.core.servlets;

import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(service = Servlet.class)
@SlingServletPaths("/bin/devfolio/hello")
public class DevfolioPathServlet extends SlingAllMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest req, SlingHttpServletResponse resp) throws IOException {
        String name = req.getParameter("name");
        JsonObject json = new JsonObject();
        json.addProperty("type", "path-based");
        json.addProperty("message", "Hello " + (name != null ? name : "DevFolio"));
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(json.toString());
    }

    @Override
    protected void doPost(SlingHttpServletRequest req, SlingHttpServletResponse resp) throws IOException {
        JsonObject json = new JsonObject();
        json.addProperty("type", "path-based POST");
        json.addProperty("received", req.getParameter("title"));
        resp.setContentType("application/json");
        resp.getWriter().write(json.toString());
    }
}
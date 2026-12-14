package exam;

import java.io.File;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;
import org.apache.tomcat.util.descriptor.web.ErrorPage;

/** Entry point. Starts an embedded Tomcat, so no separate server install is needed. */
public class App {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(
            System.getenv().getOrDefault("PORT", "8080")
        );
        Db.init(System.getProperty("db", "jdbc:h2:file:./data/exam"));

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(new File("work").getAbsolutePath());
        tomcat.setPort(port);
        tomcat.getConnector().setProperty("address", "0.0.0.0");
        tomcat.getConnector();

        Context ctx = tomcat.addWebapp("", new File("web").getAbsolutePath());
        ctx.setParentClassLoader(App.class.getClassLoader());
        ctx.setRequestCharacterEncoding("UTF-8");
        ctx.setResponseCharacterEncoding("UTF-8");
        ctx.setSessionTimeout(180);
        // Skip scanning the library jars: starts faster and keeps the console clean.
        ((org.apache.tomcat.util.scan.StandardJarScanner) ctx.getJarScanner()).setScanManifest(false);
        ctx.getJarScanner().setJarScanFilter((type, jar) -> false);

        FilterDef def = new FilterDef();
        def.setFilterName("security");
        def.setFilter(new SecurityFilter());
        ctx.addFilterDef(def);
        FilterMap map = new FilterMap();
        map.setFilterName("security");
        map.addURLPattern("/*");
        ctx.addFilterMap(map);

        add(ctx, "auth", new AuthServlet(), "/login", "/register", "/logout");
        add(ctx, "home", new HomeServlet(), "/home");
        add(ctx, "exam", new ExamServlet(), "/student/*");
        add(ctx, "teacher", new TeacherServlet(), "/teacher/*");
        add(ctx, "admin", new AdminServlet(), "/admin/*");
        add(ctx, "account", new AccountServlet(), "/account");

        for (int code : new int[] {403, 404, 500}) {
            ErrorPage page = new ErrorPage();
            page.setErrorCode(code);
            page.setLocation("/WEB-INF/views/error.jsp");
            ctx.addErrorPage(page);
        }

        tomcat.start();
        System.out.println("\n  Java Intelligent Project is running: http://localhost:" + port + "\n  Press Ctrl+C to stop.\n");
        tomcat.getServer().await();
    }

    private static void add(Context ctx, String name, jakarta.servlet.Servlet servlet, String... patterns) {
        Tomcat.addServlet(ctx, name, servlet);
        for (String p : patterns) ctx.addServletMappingDecoded(p, name);
    }
}

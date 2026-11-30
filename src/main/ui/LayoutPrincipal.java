package main.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;

/**
 * A "moldura" comum a todas as telas: barra superior e menu lateral.
 * Cada tela diz, na anotação @Route, que quer ser exibida dentro deste layout.
 */
public class LayoutPrincipal extends AppLayout {

    public LayoutPrincipal() {
        H1 titulo = new H1("Eventos e Ingressos");
        titulo.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0");

        SideNav menu = new SideNav();
        menu.addItem(new SideNavItem("Eventos", EventosView.class, VaadinIcon.CALENDAR.create()));
        menu.addItem(new SideNavItem("Novo evento", CadastroEventoView.class, VaadinIcon.PLUS.create()));
        menu.addItem(new SideNavItem("Nova venda", VendaView.class, VaadinIcon.CART.create()));
        menu.addItem(new SideNavItem("Vendas", VendasView.class, VaadinIcon.LIST.create()));
        menu.addItem(new SideNavItem("Relatórios", RelatoriosView.class, VaadinIcon.CHART.create()));

        addToNavbar(new DrawerToggle(), titulo);
        addToDrawer(menu);
    }
}

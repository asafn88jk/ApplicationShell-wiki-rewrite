package com.leumitdb.api.catalog;

import com.leumitdb.catalog.MetadataCatalogService;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leumitdb/catalog")
public class MetadataCatalogController {

    private final MetadataCatalogService catalog;

    public MetadataCatalogController(MetadataCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/sets")
    public List<MetadataSetView> listSets() {
        return catalog.listSets().stream()
                .map(set -> MetadataCatalogViews.toView(set, List.of(), List.of()))
                .toList();
    }

    @GetMapping("/sets/{setId}")
    public MetadataSetView getSet(@PathVariable UUID setId) {
        return MetadataCatalogViews.toView(catalog.getSet(setId));
    }
}

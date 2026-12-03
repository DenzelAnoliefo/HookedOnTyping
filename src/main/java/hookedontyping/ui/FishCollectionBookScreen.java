package hookedontyping.ui;

import hookedontyping.model.CollectionEntry;
import hookedontyping.model.FishSpecies;
import hookedontyping.model.PlayerAccount;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

// AI use: Wenxi Yu used ChatGPT to draft this Fish Collection Book screen.
// Prompt summary: show discovered fish from player data and hide undiscovered fish.

public class FishCollectionBookScreen extends BaseScreen {

    private final Label discovered = new Label();
    private final GridPane fishGrid = new GridPane();
    private final ComboBox<String> rarityFilter = new ComboBox<>();

    public FishCollectionBookScreen(ScreenManager screens) {
        super(screens, "Fish Collection Book", true);
    }

    @Override
    protected Node buildContent() {
        fishGrid.setHgap(20);
        fishGrid.setVgap(20);
        fishGrid.setAlignment(Pos.CENTER);
	rarityFilter.getItems().addAll(
        "All", "COMMON", "UNCOMMON", "RARE", "LEGENDARY");
	rarityFilter.setValue("All");
	rarityFilter.setOnAction(e -> onShow());
        VBox content = new VBox(30, discovered, rarityFilter, fishGrid);
        content.setAlignment(Pos.CENTER);
        return content;
    }

    @Override
    public void onShow() {
        PlayerAccount player = context.getCurrentPlayer();
        if (player == null) {
            return;
        }

        discovered.setText("Discovered "
                + player.getCollectionBook().getDiscoveredSpeciesCount()
                + " / " + FishSpecies.values().length);

        fishGrid.getChildren().clear();
        FishSpecies[] species = FishSpecies.values();
	int shown = 0;
        for (int i = 0; i < species.length; i++) {
            FishSpecies fish = species[i];
	    if (!"All".equals(rarityFilter.getValue()) && !fish.getRarity().name().equals(rarityFilter.getValue())) {
        continue;
    }
            CollectionEntry entry = player.getCollectionBook().getEntries()
                    .stream()
                    .filter(item -> item.getSpecies() == fish)
                    .findFirst()
                    .orElse(null);

            Button card = UiKit.button(entry == null ? "???" : fish.getName(), (char) 0);
            card.setPrefWidth(200);

            if (entry == null) {
                card.setDisable(true);
            } else {
                card.setOnAction(e -> Dialogs.info(screens.getWindow(),
                        fish.getName(),
                        "Rarity: " + entry.getRarity()
                        + "\nCaught: " + entry.getCatchCount()
                        + "\nLargest: " + entry.getLargestSize() + " cm"));
            }

            fishGrid.add(card, shown % 4, shown / 4);
	    shown++;
        }
    }
}
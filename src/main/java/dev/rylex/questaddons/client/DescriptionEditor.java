package dev.rylex.questaddons.client;

public interface DescriptionEditor {
    void questaddons$fixJson();

    void questaddons$insert(DescriptionInsert insert, int anchorX, int anchorY);

    EditorButtonRow questaddons$buttonRow();
}

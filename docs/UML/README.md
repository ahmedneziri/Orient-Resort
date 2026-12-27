# UML Diagram Files

- `ORIENT-RESORT.drawio` is the editable diagrams.net / draw.io source file.
- `ORIENT-RESORT-UML.pdf` is the vector PDF export for viewing, printing, and inclusion in the technical report.

Open the `.drawio` file at https://app.diagrams.net/ and choose **File → Open From → Device**. The diagram reflects the current source code under `src/`.

The diagram shows the model classes and their inheritance, composition, and association relationships, the `RestaurantService` data-structure fields, the application entry point, and the supporting benchmark, test, sorting, and dataset-generation classes.

UML notation used:

- Solid line with a hollow triangle: inheritance.
- Solid line with a filled diamond: composition / ownership.
- Solid association line: object reference.
- Dashed arrow: dependency / use.

The Princeton `algs4` types are shown as an external library package, not as classes implemented in this project.

# 3D Objects Counter - StarDist | Count linked nuclei

[Use the Fiji interface](FIJI.md) | [Arguments](#arguments) | [Result object](#result-object) | [Worked example](#worked-example) | [Export CSV](#export-csv)

## Quick example

[Install the plugin](FIJI.md#install). [Download Practice.groovy](https://raw.githubusercontent.com/Jay2owe/3DObjectsCounter-StarDist/main/demo/Practice.groovy) with **Save link as**. Open the file in the Fiji Script Editor, select **Language > Groovy** and click **Run**. The script creates its own input and prints the row count and first row. It requires no plots.

The script defines `analyze(image)`. To change settings, edit its opening lines. This is the complete wrapper around the plugin call.

```groovy
def analyze(image) {
    def options = sc.fiji.oc3dsd.api.OC3DSD.builder(image)
        .channel(1).probability(0.5d).overlap(0.4d)
        .linkingDistance(5d).minSlices(1).noMaps().build()
    def result = sc.fiji.oc3dsd.api.OC3DSD.run(options)
    def table = result.getObjects()
    return [result: result, table: table]
}
```

## Arguments

These are the settings used in this example. Optional alternatives are marked separately.

| Input or setting | Meaning |
| --- | --- |
| `image` | Single-channel intensity stack. Use a trained model appropriate for your sample. |
| `channel(1)` | Channel numbers start at one. |
| `probability(0.5d)` | Higher values reject weaker detections. |
| `overlap(0.4d)` | Overlap limit for competing detections in one plane. |
| `linkingDistance(5d)` | Maximum linking distance in pixels across planes. |
| `minSlices(1)` | Keep detections present on just one slice. Increase to reject short tracks. |
| `noMaps()` | Skip optional map outputs. Remove for visual inspection. |

## Result object

`run.table` is an ImageJ ResultsTable ready for export. It has **4 rows** in this run. `run.result` holds the plugin output, including details outside the table. The following names apply to `r = run.result` unless stated otherwise. Optional outputs may be empty or unavailable.

| Member | Meaning |
| --- | --- |
| `getObjects()` | One measurement row per retained object. |
| `getObjectCount()` | Number retained after linking and filtering. |
| `getSummary()` | Aggregate statistics for this image. |
| `getLabelImage()` | Label stack for identifying the measured objects when generated. |
| `getObjectMap(), getSurfaceMap()` | Optional filled and surface views. |
| `getCentroidMap(), getCentreOfMassMap()` | Optional geometric and intensity-weighted centres. |
| `getSingleSliceObjects(), getDroppedShortObjects()` | Single-plane counts and removals by minimum depth. |
| `getDroppedByDetectorFilters(), getDroppedByObjectFilters()` | Rejections before and after linking respectively. |
| `getElapsedMs()` | Wall time in milliseconds. |

## Accessing results

Insert these lines immediately after `def run = analyze(image)` in [the script](../demo/Practice.groovy). Row indices start at zero. Use the exact column heading, including spaces and units.

```groovy
def r = run.result
println r.getObjectCount()
println r.getDroppedShortObjects()
println run.table.getHeadings()
if (run.table.size()) {
    println run.table.getValue("Label", 0)
}
```

## Worked example

The image contains four bright blocks on three consecutive planes. The bundled versatile fluorescence model found four objects. Their outlines are predictions, so their measured volumes can differ from the 192 voxels in each input block. Compare the detections with the input before interpreting the number as a cell count.

Selected columns from the practice CSV. For longer tables the first two rows and last row are shown.

| Label | Slices | Volume (pixel^3) | Mean | Detector_Quality_Mean |
| --- | --- | --- | --- | --- |
| 1 | 3 | 222 | 167.568 | 0.709 |
| 2 | 3 | 219 | 84.932 | 0.796 |
| 4 | 3 | 204 | 43.382 | 0.831 |

To inspect all rows, uncomment `table.show("Measurements")` in the script.

## Export CSV

Insert this after the analysis call. The temporary filename prevents overwriting earlier results. The printed path identifies the saved file.

```groovy
def csv = File.createTempFile("measurements-", ".csv", new File(System.getProperty("user.home")))
run.table.saveAs(csv.path)
println csv.path
```

## Use your own data

Save the downloaded script in your home folder. In a **new** Groovy script, load its method without running the practice input. Select the input image first.

```groovy
def script = new GroovyShell(this.class.classLoader).parse(new File(System.getProperty("user.home"), "Practice.groovy"))
def image = ij.IJ.getImage()
def run = script.analyze(image)
def r = run.result
println run.table.size()
```

## Troubleshooting

Install the StarDist runtime from the plugin prompt first. A missing model stops inference before any rows are produced.

def analyze(image) {
    def options = sc.fiji.oc3dsd.api.OC3DSD.builder(image)
        .channel(1).probability(0.5d).overlap(0.4d)
        .linkingDistance(5d).minSlices(1).noMaps().build()
    def result = sc.fiji.oc3dsd.api.OC3DSD.run(options)
    def table = result.getObjects()
    return [result: result, table: table]
}

def stack = { title, shift, multiplier ->
    def pixels = new ij.ImageStack(64, 64)
    for (int z = 1; z <= 5; z++) {
        def plane = new ij.process.ShortProcessor(64, 64)
        if (z >= 2 && z <= 4) {
            for (int id = 1; id <= 4; id++) {
                int x = 12 + 32 * ((id - 1) % 2) + shift
                int y = 12 + 32 * ((id - 1) >> 1)
                plane.setValue(id * multiplier)
                plane.setRoi(x, y, 8, 8)
                plane.fill()
                plane.resetRoi()
            }
        }
        pixels.addSlice(plane)
    }
    new ij.ImagePlus(title, pixels)
}
def image = stack("Signal", 0, 50)

def run = analyze(image)
def result = run.result
def table = run.table
println table.size()
if (table.size()) println table.getRowAsString(0)
// Uncomment to display or export. Choose an unused filename.
// table.show("Measurements")
// table.saveAs(new File(System.getProperty("user.home"), "measurements.csv").path)
def output = System.getProperty("practice.csv")
if (output) table.saveAs(output)
return table

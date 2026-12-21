import Shared
import SwiftUI

@main
struct iOSApp: App {
    init() {
        MainViewControllerKt.InitApp()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

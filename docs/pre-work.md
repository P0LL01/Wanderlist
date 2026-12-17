# Pre-work: setting up your laptop

Do this **before day 1** if you can. If not, start the downloads in the first minutes of day 1.
The downloads are large (about 10 GB in total) and slow when six people use the same network.

## Requirements

| | Minimum | Better |
|---|---|---|
| RAM | 8 GB | 16 GB |
| Free disk space | 20 GB | 30 GB |
| Operating system | macOS 13+, Windows 10/11 64-bit, or Linux | |
| Internet | Yes, for downloads and for the app | |

If your laptop is below the minimum, tell the instructor. You can use a physical phone instead of the emulator.

## 1. Install Android Studio

1. Download Android Studio from <https://developer.android.com/studio>.
2. Install it with all the default options.
3. On the first start choose **Standard** setup. It downloads the Android SDK (several GB). Let it finish.
4. If your company laptop asks for an admin password or blocks the download, tell the instructor now.

Android Studio includes its own Java (JDK), so you need nothing else.

## 2. Install Git and connect to Bitbucket

1. Check that Git is installed by running this in a terminal. If it is missing, install it from <https://git-scm.com>.

   ```bash
   git --version
   ```

2. Tell Git who you are. This name appears next to your commits:

   ```bash
   git config --global user.name "Your Name"
   git config --global user.email "your.name@etraveligroup.com"
   ```

3. Create an SSH key, if you do not have one yet. Press Enter at every question:

   ```bash
   ssh-keygen -t ed25519 -C "your.name@etraveligroup.com"
   ```

4. Add the key to Bitbucket. Show the public key and copy the whole line it prints:

   ```bash
   cat ~/.ssh/id_ed25519.pub
   ```

   Then open <https://git.etraveli.net>, click your picture at the top right, **Manage account > SSH keys > Add key**, paste the line and save.

If anything here fails, tell the instructor before day 1.

## 3. Choose how you will run the app

Pick **one** (or both).

### Option A: the emulator (a virtual phone)

1. In Android Studio open **Tools > Device Manager**.
2. Click **Create device**, pick **Pixel 8** (or any Pixel), click **Next**.
3. Choose a system image, **API 35** or newer, and click the download arrow next to it. Finish and wait.
4. Click the play button next to the device to start it. The first start is slow.

If the emulator is very slow or crashes, you probably do not have enough RAM. Use option B.

### Option B: your own Android phone

1. On the phone open **Settings > About phone** and tap **Build number** 7 times. This turns on "Developer options".
2. Open **Settings > Developer options** and switch on **USB debugging**.
3. Connect the phone to the laptop with a USB cable and accept the "Allow USB debugging" question on the phone.
4. In Android Studio the phone appears in the device drop-down at the top.

On Windows you may also need the USB driver from your phone maker.

## 4. Get the course project

Clone the project on the branch `day1/start`, go into the folder, create your own branch and push it once. Use your own first name, in lower case, instead of `anna` (more about branches in [git-workflow.md](git-workflow.md)):

```bash
git clone -b day1/start ssh://git@git.etraveli.net:7999/mapp/android-intern-course.git
cd android-intern-course
git checkout -b intern/anna
git push -u origin intern/anna
```

If cloning or pushing is refused, your SSH key is not set up yet (step 2). Tell the instructor.

## 5. Open and run the app

1. Start Android Studio and choose **Open** (not "New Project").
2. Select the `android-intern-course` folder, the one that contains `settings.gradle.kts`.
3. Wait until the Gradle sync at the bottom of the window finishes. The first time can take several minutes.
4. Pick your emulator or phone in the device list at the top and press the green **Run** button.

You should see the starter app: a title and a short list of destinations. If you do, you are ready for day 1.

## If something goes wrong

| Problem | Try this |
|---|---|
| "SDK not found" | Android Studio > **Settings > Languages & Frameworks > Android SDK**, install the SDK platform and tools |
| Emulator is very slow | Close other programs. Use the physical phone. Check that virtualisation is enabled in the BIOS (Windows/Linux) |
| Phone not listed | Try another USB cable (some only charge). Set USB mode to "File transfer". Run `adb devices` |
| Gradle sync is stuck | Wait 5 minutes on the first time. Check your internet and the proxy settings |
| No Run button, no `app` module | You are probably on `main`, which has no app. Run `git branch --show-current`; it must show your branch. Then **File > Close Project**, delete the hidden `.idea` folder in the project, and open the folder again |
| `Permission denied (publickey)` when cloning | Your SSH key is missing or not added to Bitbucket. Do step 2 again or ask the instructor |
| Proxy or firewall blocks the download | Ask the instructor. Settings > **Appearance & Behavior > System Settings > HTTP Proxy** |

## Plan B if the installation fails

You can still follow day 1 without Android Studio. Use the online editor at <https://play.kotlinlang.org> for all Kotlin exercises and pair up with a neighbour for the app part.

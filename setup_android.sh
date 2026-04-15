#!/bin/bash
set -e

# Configuration
CONDA_PATH="/home/zoro/miniconda3/bin/conda"
PROJECT_DIR="/home/zoro/Downloads/fucking java/SmartBudgetPlanner"
SDK_DIR="$PROJECT_DIR/android-sdk"
ENV_NAME="android-budget-planner"
CMDLINE_URL="https://dl.google.com/android/repository/commandlinetools-linux-14742923_latest.zip"

mkdir -p "$SDK_DIR"
cd "$PROJECT_DIR"

echo "Checking Conda environment..."
if ! $CONDA_PATH env list | grep -q $ENV_NAME; then
    echo "Creating Conda environment..."
    $CONDA_PATH create -y -n $ENV_NAME openjdk=17
else
    echo "Conda environment already exists. Skipping creation."
fi

# Set Java environment variables for this script
export JAVA_HOME="/home/zoro/miniconda3/envs/$ENV_NAME"
export PATH="$JAVA_HOME/bin:$PATH"

echo "Using Java at: $(which java)"
echo "JAVA_HOME is: $JAVA_HOME"

echo "Downloading Android Command Line Tools..."
if [ ! -d "$SDK_DIR/cmdline-tools/latest" ]; then
    curl -L $CMDLINE_URL -o cmdline-tools.zip
    unzip -q cmdline-tools.zip -d "$SDK_DIR"
    rm cmdline-tools.zip

    # The cmdline-tools unzip into 'cmdline-tools', but sdkmanager expects them in 'cmdline-tools/latest'
    mkdir -p "$SDK_DIR/cmdline-tools/latest"
    mv "$SDK_DIR/cmdline-tools/bin" "$SDK_DIR/cmdline-tools/latest/"
    mv "$SDK_DIR/cmdline-tools/lib" "$SDK_DIR/cmdline-tools/latest/"
    mv "$SDK_DIR/cmdline-tools/source.properties" "$SDK_DIR/cmdline-tools/latest/"
else
    echo "Command line tools already present."
fi

echo "Installing Android SDK components (Minimal)..."
# We need to accept licenses first
yes | "$SDK_DIR/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK_DIR" --licenses
# Now install components
yes | "$SDK_DIR/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK_DIR" --install "platforms;android-34" "build-tools;34.0.0" "platform-tools"

echo "Creating local.properties..."
echo "sdk.dir=$SDK_DIR" > local.properties

echo "Setup complete. To build, use: ./gradlew assembleDebug"

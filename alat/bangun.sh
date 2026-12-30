# Kompilasi mesin, alat latih, dan tes ke out/
set -e
cd "$(dirname "$0")/.."; J=app/src/main/java/id/filemon/cekchat; rm -rf out; mkdir out
javac -encoding UTF-8 -d out $J/{Detektor,Model,Samaran,Sorotan,Belajar,Csv}.java latih/*.java tes/*.java

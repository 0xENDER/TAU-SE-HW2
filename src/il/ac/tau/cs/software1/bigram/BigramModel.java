package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        if (fileName == null) {
            return null;
        }

        File inputFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(inputFile)); 

        String[] vocab = new String[MAX_VOCABULARY_SIZE];
        int count = 0;

        // Read the file (line by line)
        String line;
        boolean allowCollection = true;
        while ((line = bufferedReader.readLine()) != null && allowCollection) {
            String[] dirty = line.trim().split("\\s+"); // We can safely ignore whitespace padding
            for (String potentialWord : dirty) {
                // Collect normalised words
                if ((potentialWord = normalizeWord(potentialWord)) != null && findIndex(vocab, potentialWord) == ELEMENT_NOT_FOUND) {
                    vocab[count++] = potentialWord;
                    if (count >= MAX_VOCABULARY_SIZE) {
                        allowCollection = false;
                        break; // Exit internal loop
                    }
                }
            }
        }
        bufferedReader.close();

        // Trim the vocabulary
        String[] finalVocab = new String[count];
        for (int i = 0; i < count; i++) {
            finalVocab[i] = vocab[i];
        }
        return finalVocab;
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        if (vocabulary == null || fileName == null) {
            return null;
        }

        File inputFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(inputFile)); 

        int[][] counts = new int[vocabulary.length][vocabulary.length];

        // Read the file (line by line)
        String line;
        int prevWordIndex;
        while ((line = bufferedReader.readLine()) != null) {
            String[] dirty = line.trim().split("\\s+"); // We can safely ignore whitespace padding
            prevWordIndex = ELEMENT_NOT_FOUND; // Treat new lines as virtual words
            for (String potentialWord : dirty) {
                int currentWordIndex = findIndex(vocabulary, normalizeWord(potentialWord));

                // Count valid pairs only!
                if (prevWordIndex != ELEMENT_NOT_FOUND && currentWordIndex != ELEMENT_NOT_FOUND) {
                    ++counts[prevWordIndex][currentWordIndex];
                }

                prevWordIndex = currentWordIndex;
            }
        }
        bufferedReader.close();

        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        // Construct dest. paths
        String vocabDest = fileName + VOC_FILE_SUFFIX,
            countsDest = fileName + COUNTS_FILE_SUFFIX;

        // Reserve files & writers
        File vocabFile = new File(vocabDest),
            countsFile = new File(countsDest);
        BufferedWriter vocabBufferedWriter = new BufferedWriter(new FileWriter(vocabFile)),
            countsBufferedWriter = new BufferedWriter(new FileWriter(countsFile));

        // Print-like support
        PrintWriter vocabPrint = new PrintWriter(vocabBufferedWriter),
            countsPrint = new PrintWriter(countsBufferedWriter);

        // Construct vocab archive
        vocabPrint.format("%d words%n", mVocabulary.length);
        for (int i = 0; i < mVocabulary.length; i++) {
            vocabPrint.format("%d,%s%n", i, mVocabulary[i]);
        }
        vocabPrint.close();

        // Construct counts archive
        for (int i = 0; i < mBigramCounts.length; i++) {
            for (int j = 0; j < mBigramCounts[i].length; j++) {
                if (mBigramCounts[i][j] != 0) {
                    countsPrint.format("%d,%d:%d%n", i, j, mBigramCounts[i][j]);
                }
            }
        }
        countsPrint.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        // Construct dest. paths
        String vocabDest = fileName + VOC_FILE_SUFFIX,
            countsDest = fileName + COUNTS_FILE_SUFFIX;

        // Reserve files & writers
        File vocabFile = new File(vocabDest),
            countsFile = new File(countsDest);
        BufferedReader vocabBufferedReader = new BufferedReader(new FileReader(vocabFile)),
            countsBufferedReader = new BufferedReader(new FileReader(countsFile));

        // Aquire vocab length
        // (Assuming a valid format!)
        int length = Integer.parseInt(vocabBufferedReader.readLine().split(" ")[0]);

        // Output
        String[] vocab = new String[length];
        int[][] counts = new int[length][length];

        // Read vocab archive
        // (Only reading token lines now!)
        String line;
        while ((line = vocabBufferedReader.readLine()) != null) {
            // Exctract data
            // (No ordinal validation)
            String[] data = line.split(",", 2); // Limit splitting to the first comma!
            vocab[Integer.parseInt(data[0])] = data[1];
        }
        vocabBufferedReader.close();

        // Read counts archive
        while ((line = countsBufferedReader.readLine()) != null) {
            // Exctract data
            String[] data = line.split(",|:");
            counts[Integer.parseInt(data[0])][Integer.parseInt(data[1])]
                = Integer.parseInt(data[2]);
        }
        countsBufferedReader.close();

        // Replace internal module
        mVocabulary = vocab;
        mBigramCounts = counts;
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        String[] words = sentence.split(" ");
        if (words.length == 1) {
            return "".equals(words[0]) || // An empty sentence is legal
                getWordIndex(words[0]) != ELEMENT_NOT_FOUND; // A one-word sentence if legal iif it exists in the vocab.
        }

        // Look for non-existing consecutive pairwise combinations
        int prevWordIndex = getWordIndex(words[0]);
        if (prevWordIndex == ELEMENT_NOT_FOUND) {
            return false;
        }
        for (int i = 1; i < words.length; i++) {
            int currentWordIndex = getWordIndex(words[i]);
            if (currentWordIndex == ELEMENT_NOT_FOUND ||
                mBigramCounts[prevWordIndex][currentWordIndex] == 0) {
                return false;
            }

            prevWordIndex = currentWordIndex;
        }
        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}

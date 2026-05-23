import org.jsoup.select.Elements;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import java.util.*;

/**
 * 
 * WikiPhilosophy is a Java program that tests the "Getting to Philosophy"
 * conjecture on Wikipedia. This is the file where the main method is located,
 * and where the user can input a Wikipedia link or test default links.
 * 
 * Author: Pasha Loguinov
 * Date: 5/22/2026
 * 
 */

public class WikiPhilosophy {
    public static void main(String[] args) {
        WikiFetcher wf = new WikiFetcher();
        HashSet<String> visitedLinksSet = new HashSet<>();
        String[] testLinks = {
                "https://en.wikipedia.org/wiki/Java_(programming_language)",
                "https://en.wikipedia.org/wiki/Coffee",
                "https://en.wikipedia.org/wiki/Mathematics",
                "https://en.wikipedia.org/wiki/Cat",
                "https://en.wikipedia.org/wiki/Batman",
                "https://en.wikipedia.org/wiki/Honda_Sabre",
                "https://en.wikipedia.org/wiki/Fyodor_Dostoevsky"
        };

        // Learned how to create and traverse a Java Map from Google Gemini:
        // https://share.google/aimode/eUyn4DDXXhrsgGuRR
        Map<String, Integer> testLinkCountDictionary = new HashMap<>();
        String link = "";
        boolean validResponse = false;
        Scanner keyboard = new Scanner(System.in);

        renderASCIIBanner();

        // Ask the user if they want to test the conjecture with default links
        while (!validResponse) {
            System.out.println(
                    greenANSI + "Would you like to test the conjecture with several test links? (y,n)" + resetANSI);
            String response = keyboard.next();
            if (response.equalsIgnoreCase("y")) {
                runTestLinks(testLinks, testLinkCountDictionary, visitedLinksSet, wf);
                validResponse = true;
            } else if (response.equalsIgnoreCase("n")) {
                validResponse = true;
            } else {
                System.out.println(redANSI + "Dude, it's a yes or no question. Please enter 'y' or 'n'." + resetANSI);
            }
        }

        boolean continueRunning = true;

        do {
            validResponse = false;

            // Ask the user for a Wikipedia link until they give a valid one
            while (!validResponse) {
                System.out.println(greenANSI
                        + "Enter a full Wikipedia page link (e.g., https://en.wikipedia.org/wiki/Java_(programming_language)): "
                        + resetANSI);
                link = keyboard.next();
                if (isValidStarterLink(link))
                    validResponse = true;
                else
                    System.out.println(
                            redANSI + "Nah dawg, that's not a valid Wikipedia page. Please try again." + resetANSI);
            }

            visitedLinksSet.add(extractWikiPostFixSubstring(link));

            // Keep hopping links until we find the philosophy page
            crawlUntilPhilosophy(link, visitedLinksSet, wf);
            visitedLinksSet.clear();

            validResponse = false;

            // Ask the user if they want to test another link until they give a valid
            // response
            while (!validResponse) {
                System.out.println(greenANSI + "\nWould you like to try another link? (y,n)" + resetANSI);
                String response = keyboard.next();
                if (response.equalsIgnoreCase("n")) {
                    System.out.println(greenANSI + "Thanks for testing the Getting to Philosophy Conjecture! Goodbye!"
                            + resetANSI);
                    continueRunning = false;
                    validResponse = true;
                } else if (response.equalsIgnoreCase("y")) {
                    System.out.println(greenANSI + "Sweet! Let's test another link." + resetANSI);
                    validResponse = true;
                } else {
                    System.out
                            .println(redANSI + "Bro, it's a yes or no question. Please enter 'y' or 'n'." + resetANSI);
                }
            }
        } while (continueRunning);
        keyboard.close();
    }

    // Main function to crawl through Wikipedia links until we find the Philosophy
    // page, keeping track of visited links in a set to avoid cycles and counting
    // hops for test links
    public static String crawlUntilPhilosophy(String link, HashSet<String> visitedLinksSet, WikiFetcher wf) {
        boolean philosophyFound = false;
        while (!philosophyFound) {
            if (isPagePhilosophy(link))
                philosophyFound = true;
            else
                link = "https://en.wikipedia.org/" + fetchPageAndReturnNextLink(link, visitedLinksSet, wf);
        }
        System.out.printf(greenANSI + "Philosophy page found: %s%nNumber of pages visited: %d%n%s%n", link,
                visitedLinksSet.size(), resetANSI);
        philosophyFound = false;
        return link;
    }

    // Fetch the page, find the first valid link, and return it
    public static String fetchPageAndReturnNextLink(String link, HashSet<String> visitedLinksSet, WikiFetcher wf) {
        String linkFound = "";
        try {
            System.out.println(cyanANSI + "Visiting: " + blueANSI + link.substring(0, 30) + pinkANSI
                    + link.substring(30) + resetANSI);
            Elements paragraphs = wf.fetchWikipedia(link);
            linkFound = findFirstValidLink(paragraphs, visitedLinksSet);
        } catch (Exception e) {
            System.out.println(redANSI + "Error fetching Wikipedia page: " + e + resetANSI);
        }
        return linkFound;
    }

    // Find the first valid link in body text of a page, search paragraph by
    // paragraph.
    // We are also validating links by keeping track of parenthesis count within
    // text nodes to ensure we don't choose a link within parentheses
    public static String findFirstValidLink(Elements paragraphs, HashSet<String> visitedLinksSet) {
        String linkFound = "";
        for (Element paragraph : paragraphs) {
            WikiNodeIterable iterable = new WikiNodeIterable(paragraph);
            Iterator<Node> iterator = iterable.iterator();
            int parenthesisCount = 0;
            while (iterator.hasNext()) {
                Node node = iterator.next();
                if (node.nodeName().equals("i"))
                    continue;
                parenthesisCount = updateParenthesisCount(node, parenthesisCount);
                if (isValidLink(node, parenthesisCount, visitedLinksSet)) {
                    linkFound += extractWikiPostFixSubstring(node.attr("href"));
                    break;
                }
            }
            if (!linkFound.equals(""))
                break;
        }
        return linkFound;
    }

    // Checking if a link is valid by ensuring it is not external, not within
    // parentheses, not a citation needed link, not a help page, not a wikipedia
    // meta page, and that we haven't visited it before.
    public static boolean isValidLink(Node node, int parenthesisCount, HashSet<String> visitedLinksSet) {
        String nodeHref = "";
        if (node.nodeName().equals("a"))
            nodeHref = node.attr("href");
        else
            return false;
        if (nodeHref.startsWith("#")
                || !nodeHref.contains("/wiki/")
                || nodeHref.endsWith("Citation_needed")
                || nodeHref.contains("#")
                || nodeHref.contains("Help:")
                || node.attr("class").contains("new") || parenthesisCount != 0
                || visitedLinksSet.contains(extractWikiPostFixSubstring(nodeHref))) {
            return false;
        }
        visitedLinksSet.add(extractWikiPostFixSubstring(nodeHref));
        return true;
    }

    // Checking if the user's input link is a valid Wikipedia page link that we can
    // start with
    public static boolean isValidStarterLink(String link) {
        return (link.endsWith("Citation_needed")
                || link.contains("#")
                || link.contains("Wikipedia:")
                || !link.startsWith("https://en.wikipedia.org/wiki/")) ? false : true;
    }

    // Helper function to extract the portion of a Wikipedia link from wiki/
    // inclusive to the end, so that we can keep track of visited links without
    // worrying about the full URL structure
    public static String extractWikiPostFixSubstring(String link) {
        return link.substring(link.indexOf("wiki/"));
    }

    // Update parenthesis count by counting the number of opening and closing
    // parentheses in a text node. Use this count to validate links by ensuring we
    // don't choose links within parentheses.
    public static int updateParenthesisCount(Node node, int parenthesisCount) {
        if (node.nodeName().equals("#text")) {
            for (int i = 0; i < node.toString().length(); i++) {
                if (node.toString().charAt(i) == '(')
                    parenthesisCount++;
                if (node.toString().charAt(i) == ')')
                    parenthesisCount--;
            }
        }
        return parenthesisCount;
    }

    // Check if the page we landed on is the Philosophy page by checking if the link
    public static boolean isPagePhilosophy(String link) {
        return link.endsWith("Philosophy");
    }

    // "Digital" font banner from: https://www.asciiart.eu/text-to-ascii-art
    public static void renderASCIIBanner() {
        System.out.println(yellowANSI
                + "+-+-+-+-+-+-+-+ +-+-+-+-+ +-+-+-+ +-+-+-+-+-+-+-+\n|P|a|s|h|a|'|s| |W|i|k|i| |W|e|b| |C|r|a|w|l|e|r|\n+-+-+-+-+-+-+-+ +-+-+-+-+ +-+-+-+ +-+-+-+-+-+-+-+\n\nTest the Getting to Philosophy Conjecture!\n"
                + resetANSI);
    }

    // Function to run the test links and store results in a dictionary for
    // rendering a histogram comparing the hopping amounts for each test link
    public static void runTestLinks(String[] testLinks, Map<String, Integer> testLinkCountDictionary,
            HashSet<String> visitedLinksSet, WikiFetcher wf) {
        for (String testLink : testLinks) {
            String link = testLink;
            String testLinkSubstring = testLink.substring(30);
            visitedLinksSet.add(extractWikiPostFixSubstring(testLink));
            System.out.println(yellowANSI + "Testing link: " + testLinkSubstring + resetANSI);
            crawlUntilPhilosophy(link, visitedLinksSet, wf);
            testLinkCountDictionary.put(testLinkSubstring, visitedLinksSet.size());
            visitedLinksSet.clear();
        }
        renderTestLinkResults(testLinkCountDictionary);
    }

    // Traversing through a dictionary of test links and their corresponding hop
    // counts to render a histogram
    public static void renderTestLinkResults(Map<String, Integer> testLinkCountDictionary) {
        System.out.println(yellowANSI
                + "-----------------------------------------\n|          COMPARING LINK HOPS          |\n-----------------------------------------"
                + resetANSI);
        int colorIndex = 0;
        for (Map.Entry<String, Integer> wikiLink : testLinkCountDictionary.entrySet()) {
            String key = wikiLink.getKey();
            Integer value = wikiLink.getValue();
            System.out.printf("%n%s => %s%s[%s]%s | %s", pinkANSI + key,
                    buildSpaceString(key.length()), cyanANSI, value,
                    purpleANSI,
                    buildHistogramBar(value, backgroundColors[colorIndex]));
            colorIndex++;
        }
        System.out.println("\n");
    }

    // Build an individual bar with a specified length and background color for the
    // histogram rendering of test link results
    public static String buildHistogramBar(int count, String backgroundColor) {
        String bar = "";
        for (int i = 0; i < count; i++)
            bar += " ";
        return backgroundColor + bar + resetANSI;
    }

    // Creating a string of spaces of a specified length to help with formatting the
    // test link histogram
    public static String buildSpaceString(int stringLength) {
        String spaceString = "";
        for (int i = 0; i < (27 - stringLength); i++)
            spaceString += " ";
        return spaceString;
    }

    // Color ANSI codes learned from Google Gemini:
    // https://share.google/aimode/NVuwt5uVjmj77Gw0x
    public static String greenANSI = "\u001B[32m";
    public static String yellowANSI = "\u001B[33m";
    public static String redANSI = "\u001B[31m";
    public static String pinkANSI = "\u001b[38;2;255;182;193m";
    public static String cyanANSI = "\u001b[96m";
    public static String purpleANSI = "\u001b[35m";
    public static String blueANSI = "\u001b[94m";
    public static String greenBackgroundANSI = "\u001b[42m";
    public static String yellowBackgroundANSI = "\u001b[43m";
    public static String redBackgroundANSI = "\u001b[41m";
    public static String blueBackgroundANSI = "\u001b[44m";
    public static String cyanBackgroundANSI = "\u001b[46m";
    public static String purpleBackgroundANSI = "\u001b[45m";
    public static String brightBlueBackgroundANSI = "\u001b[104m";
    public static String resetANSI = "\u001B[0m";
    public static String[] backgroundColors = { greenBackgroundANSI, yellowBackgroundANSI, redBackgroundANSI,
            blueBackgroundANSI, cyanBackgroundANSI, purpleBackgroundANSI, brightBlueBackgroundANSI };
}
